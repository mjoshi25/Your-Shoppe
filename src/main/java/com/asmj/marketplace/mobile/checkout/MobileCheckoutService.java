package com.asmj.marketplace.mobile.checkout;

import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.commission.CommissionService;
import com.asmj.marketplace.delivery.GoogleRoutesService;
import com.asmj.marketplace.model.*;
import com.asmj.marketplace.mobile.cart.MobileCart;
import com.asmj.marketplace.mobile.cart.MobileCartRepository;
import com.asmj.marketplace.mobile.checkout.dto.*;
import com.asmj.marketplace.notification.NotificationService;
import com.asmj.marketplace.order.*;
import com.asmj.marketplace.product.*;
import com.asmj.marketplace.repository.*;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class MobileCheckoutService {
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    private final MobileCartRepository carts;
    private final ProductRepository products;
    private final UserAccountRepository users;
    private final VendorProfileRepository profiles;
    private final MarketplaceOrderRepository orders;
    private final StockMovementRepository stockMovements;
    private final CommissionService commissions;
    private final GoogleRoutesService routes;
    private final NotificationService notifications;
    private final AuditService audit;

    public MobileCheckoutService(MobileCartRepository carts, ProductRepository products, UserAccountRepository users,
            VendorProfileRepository profiles, MarketplaceOrderRepository orders, StockMovementRepository stockMovements,
            CommissionService commissions, GoogleRoutesService routes, NotificationService notifications, AuditService audit) {
        this.carts=carts; this.products=products; this.users=users; this.profiles=profiles; this.orders=orders;
        this.stockMovements=stockMovements; this.commissions=commissions; this.routes=routes;
        this.notifications=notifications; this.audit=audit;
    }

    public Map<String,Object> summary(String email) {
        UserAccount buyer=customer(email);
        MobileCart cart=carts.findByCustomerUserId(buyer.getId()).orElseThrow(()->new IllegalArgumentException("Your cart is empty."));
        List<Product> ps=cartProducts(cart);
        String vendorId=ps.get(0).getVendorUserId();
        VendorProfile profile=profiles.findByUserId(vendorId).orElseThrow(()->new IllegalArgumentException("Shop profile is unavailable."));
        if(commissions.hasOverdueCommission(vendorId)) throw new IllegalArgumentException("This vendor cannot accept new orders because of an overdue marketplace commission settlement.");
        List<Map<String,Object>> slotsDelivery=slotOptions(profile.getDeliverySlotDefinitions());
        List<Map<String,Object>> slotsPickup=slotOptions(profile.getPickupSlotDefinitions());
        Map<String,Object> shop=new LinkedHashMap<>();
        shop.put("name",profile.getBusinessName()); shop.put("address",profile.getAddressLine());
        shop.put("city",profile.getCity()); shop.put("state",profile.getState()); shop.put("pinCode",profile.getPinCode());
        shop.put("homeDelivery",profile.isHomeDelivery()); shop.put("pickupFromShop",profile.isPickupFromShop());
        shop.put("baseDeliveryCharge",zero(profile.getDeliveryCharge()));
        shop.put("distanceBasedDeliveryEnabled",profile.isDistanceBasedDeliveryEnabled() && profile.isHomeDelivery());
        shop.put("freeDeliveryDistanceKm",profile.getFreeDeliveryDistanceKm());
        shop.put("extraDeliveryRatePerKm",profile.getExtraDeliveryRatePerKm());
        shop.put("serviceablePinCodes",profile.getServiceablePinCodes());
        shop.put("upiConfigured",profile.getUpiId()!=null&&!profile.getUpiId().isBlank());
        Map<String,Object> customerData=Map.of("fullName",safe(buyer.getFullName()),"mobile",safe(buyer.getMobile()),
                "address",safe(buyer.getAddressLine()),"city",safe(buyer.getCity()),"state",safe(buyer.getState()),"pinCode",safe(buyer.getPinCode()));
        BigDecimal subtotal=ps.stream().map(p->p.getPrice().multiply(BigDecimal.valueOf(cart.getItems().stream().filter(i->i.getProductId().equals(p.getId())).findFirst().orElseThrow().getQuantity()))).reduce(BigDecimal.ZERO,BigDecimal::add);
        return Map.of("shop",shop,"customer",customerData,"deliverySlots",slotsDelivery,"pickupSlots",slotsPickup,
                "minimumOrderDate",LocalDate.now(ZONE).plusDays(1).toString(),"maximumOrderDate",LocalDate.now(ZONE).plusDays(60).toString(),
                "subtotal",subtotal,"itemCount",cart.getItems().stream().mapToInt(i->i.getQuantity()).sum());
    }

    public Map<String,Object> quote(String email, DeliveryQuoteRequest request) {
        UserAccount buyer=customer(email);
        MobileCart cart=carts.findByCustomerUserId(buyer.getId()).orElseThrow(()->new IllegalArgumentException("Your cart is empty."));
        List<Product> ps=cartProducts(cart); VendorProfile profile=profiles.findByUserId(ps.get(0).getVendorUserId()).orElseThrow();
        if(!profile.isHomeDelivery()||!profile.isDistanceBasedDeliveryEnabled()) throw new IllegalArgumentException("Distance-based delivery pricing is not enabled for this shop.");
        validateAddress(request,profile);
        if(profile.getLatitude()==null||profile.getLongitude()==null) throw new IllegalArgumentException("The shop has not saved its map location. Please contact the shop or choose pickup.");
        if(request.deliveryLatitude()==null||request.deliveryLongitude()==null) throw new IllegalArgumentException("Select your delivery location on the map before calculating the delivery charge.");
        BigDecimal km=routes.drivingDistanceKm(profile.getLatitude(),profile.getLongitude(),request.deliveryLatitude(),request.deliveryLongitude());
        BigDecimal free=profile.getFreeDeliveryDistanceKm(); int chargeable=km.subtract(free).max(BigDecimal.ZERO).setScale(0,RoundingMode.CEILING).intValueExact();
        BigDecimal rate=profile.getExtraDeliveryRatePerKm(); BigDecimal charge=rate.multiply(BigDecimal.valueOf(chargeable)).setScale(2,RoundingMode.HALF_UP);
        return Map.of("distanceKm",km,"freeDistanceKm",free,"chargeableKm",chargeable,"ratePerKm",rate,"deliveryCharge",charge,
                "message",km.compareTo(free)<=0?"Delivery is within the free-distance allowance.":"Driving distance calculated.");
    }

    public Map<String,Object> place(String email, MobileCheckoutRequest request) {
        UserAccount buyer=customer(email);
        MobileCart cart=carts.findByCustomerUserId(buyer.getId()).orElseThrow(()->new IllegalArgumentException("Your cart is empty."));
        List<Product> ps=cartProducts(cart);
        String vendorId=ps.get(0).getVendorUserId();
        if(commissions.hasOverdueCommission(vendorId)) throw new IllegalArgumentException("This vendor cannot accept new orders because of an overdue marketplace commission settlement.");
        if(ps.stream().anyMatch(p->!vendorId.equals(p.getVendorUserId()))) throw new IllegalArgumentException("An order can contain products from one vendor only.");
        VendorProfile profile=profiles.findByUserId(vendorId).orElseThrow(()->new IllegalArgumentException("Shop profile is unavailable."));
        String fulfilment=request.fulfilmentMethod().trim().toUpperCase(Locale.ROOT);
        boolean delivery="DELIVERY".equals(fulfilment);
        if(!delivery&&!"PICKUP".equals(fulfilment)) throw new IllegalArgumentException("Choose home delivery or shop pickup.");
        if(delivery&&!profile.isHomeDelivery()) throw new IllegalArgumentException("This shop does not offer home delivery.");
        if(!delivery&&!profile.isPickupFromShop()) throw new IllegalArgumentException("This shop does not offer pickup.");
        if(delivery) validateAddress(new DeliveryQuoteRequest(request.deliveryAddress(),request.deliveryCity(),request.deliveryState(),request.deliveryPinCode(),request.deliveryLatitude(),request.deliveryLongitude()),profile);
        LocalDate date;
        try { date=LocalDate.parse(request.requestedDate()); } catch(Exception ex) { throw new IllegalArgumentException("Choose a valid order date."); }
        LocalDate today=LocalDate.now(ZONE);
        if(!date.isAfter(today)||date.isAfter(today.plusDays(60))) throw new IllegalArgumentException("Choose a date from tomorrow through the next 60 days.");
        String slot=validateSlot(delivery?profile.getDeliverySlotDefinitions():profile.getPickupSlotDefinitions(),request.requestedSlotKey(),date);
        int capacity=slotCapacity(delivery?profile.getDeliverySlotDefinitions():profile.getPickupSlotDefinitions(),slot);
        if(orders.countByVendorUserIdAndFulfilmentMethodAndRequestedDateAndRequestedSlotKeyAndStatusNot(vendorId,fulfilment,date,slot,OrderStatus.CANCELLED)>=capacity)
            throw new IllegalArgumentException("This time slot is full. Please select another slot.");
        PaymentMethod payment;
        try { payment=PaymentMethod.valueOf(request.paymentMethod().trim().toUpperCase(Locale.ROOT)); }
        catch(Exception ex) { throw new IllegalArgumentException("Choose COD or UPI payment."); }
        if(payment==PaymentMethod.UPI&&(profile.getUpiId()==null||profile.getUpiId().isBlank())) throw new IllegalArgumentException("This shop has not configured a UPI ID. Choose COD or contact the shop.");
        BigDecimal subtotal=BigDecimal.ZERO;
        MarketplaceOrder order=new MarketplaceOrder();
        for(Product p:ps) {
            int qty=cart.getItems().stream().filter(i->i.getProductId().equals(p.getId())).findFirst().orElseThrow().getQuantity();
            if(p.getStatus()!=ProductStatus.ACTIVE||p.getStockQuantity()==null||qty<1||qty>p.getStockQuantity()) throw new IllegalArgumentException("Stock changed for "+p.getName()+". Please review your cart.");
            OrderItem item=new OrderItem(p.getId(),p.getName(),p.getImageUrl(),qty,p.getPrice()); order.getItems().add(item); subtotal=subtotal.add(item.getLineTotal());
        }
        BigDecimal deliveryCharge=BigDecimal.ZERO;
        if(delivery) {
            if(profile.isDistanceBasedDeliveryEnabled()) {
                if(profile.getLatitude()==null||profile.getLongitude()==null||request.deliveryLatitude()==null||request.deliveryLongitude()==null)
                    throw new IllegalArgumentException("Shop and delivery map locations are required for distance-based delivery.");
                BigDecimal km=routes.drivingDistanceKm(profile.getLatitude(),profile.getLongitude(),request.deliveryLatitude(),request.deliveryLongitude());
                BigDecimal free=profile.getFreeDeliveryDistanceKm(); int chargeable=km.subtract(free).max(BigDecimal.ZERO).setScale(0,RoundingMode.CEILING).intValueExact();
                BigDecimal rate=profile.getExtraDeliveryRatePerKm(); deliveryCharge=rate.multiply(BigDecimal.valueOf(chargeable)).setScale(2,RoundingMode.HALF_UP);
                order.setDeliveryOriginAddress(String.join(", ",Arrays.asList(profile.getAddressLine(),profile.getCity(),profile.getState(),profile.getPinCode(),"India").stream().filter(x->x!=null&&!x.isBlank()).toList()));
                order.setDeliveryDistanceKm(km); order.setDeliveryFreeDistanceKm(free); order.setDeliveryRatePerKm(rate); order.setDeliveryChargeableKm(chargeable);
            } else deliveryCharge=zero(profile.getDeliveryCharge());
        }
        order.setOrderNumber("ASMJ-"+UUID.randomUUID().toString().substring(0,8).toUpperCase(Locale.ROOT));
        order.setCustomerUserId(buyer.getId()); order.setCustomerName(buyer.getFullName()); order.setCustomerMobile(buyer.getMobile()); order.setCustomerEmail(buyer.getEmail());
        order.setVendorUserId(vendorId); order.setVendorName(ps.get(0).getVendorName()); order.setVendorUpiId(profile.getUpiId());
        order.setFulfilmentMethod(fulfilment); order.setDeliveryAddress(delivery?request.deliveryAddress().trim():"Vendor shop pickup");
        order.setDeliveryCity(delivery?safe(request.deliveryCity()):""); order.setDeliveryState(delivery?safe(request.deliveryState()):"");
        order.setDeliveryPinCode(delivery?safe(request.deliveryPinCode()):""); if(delivery){order.setDeliveryLatitude(request.deliveryLatitude());order.setDeliveryLongitude(request.deliveryLongitude());}
        order.setCustomerNote(safe(request.customerNote()).trim()); order.setRequestedDate(date); order.setRequestedSlotKey(slot);
        order.setPaymentMethod(payment); order.setPaymentStatus(PaymentStatus.PENDING); order.setSubtotal(subtotal); order.setDeliveryCharge(deliveryCharge);
        order.setDiscountAmount(BigDecimal.ZERO); order.setTotal(subtotal.add(deliveryCharge).setScale(2,RoundingMode.HALF_UP));
        order.setCreatedAt(Instant.now()); order.setUpdatedAt(Instant.now());
        order.getStatusHistory().add(new OrderStatusEvent(OrderStatus.PLACED,"Order placed through ASMJ Shoppe Android. UPI payment, if selected, can be submitted after vendor acceptance.",buyer.getFullName(),"CUSTOMER"));
        MarketplaceOrder saved=orders.save(order);
        for(Product p:ps) {
            int previous=p.getStockQuantity(); int qty=cart.getItems().stream().filter(i->i.getProductId().equals(p.getId())).findFirst().orElseThrow().getQuantity();
            p.setStockQuantity(previous-qty); p.setStockUpdatedAt(Instant.now()); products.save(p);
            StockMovement movement=new StockMovement(); movement.setProductId(p.getId()); movement.setVendorUserId(p.getVendorUserId());
            movement.setProductName(p.getName()); movement.setPreviousQuantity(previous); movement.setNewQuantity(previous-qty);
            movement.setReason("Order "+saved.getOrderNumber()); movement.setChangedBy(buyer.getEmail()); movement.setCreatedAt(Instant.now()); stockMovements.save(movement);
        }
        carts.delete(cart);
        notifications.notifyUser(vendorId,"New order received","Order "+saved.getOrderNumber()+" has been placed. Review and accept or reject it.","ORDER",saved.getId());
        audit.record(buyer.getEmail(),"CUSTOMER","ORDER_PLACED","ORDER",saved.getId(),"Android order "+saved.getOrderNumber()+"; "+payment+"; "+fulfilment+"; "+date+" "+slot);
        return Map.of("orderId",saved.getId(),"orderNumber",saved.getOrderNumber(),"subtotal",subtotal,"deliveryCharge",deliveryCharge,
                "total",saved.getTotal(),"paymentMethod",payment.name(),"paymentStatus",saved.getPaymentStatus().name(),
                "message",payment==PaymentMethod.UPI?"Order placed. Pay the vendor directly only after the vendor accepts your order.":"Order placed successfully.");
    }

    private UserAccount customer(String email) {
        UserAccount u=users.findByEmailIgnoreCase(email).orElseThrow(()->new IllegalArgumentException("Account not found."));
        if(!u.isEnabled()||u.getRole()!=Role.ROLE_CUSTOMER) throw new IllegalArgumentException("An active customer account is required for checkout.");
        return u;
    }
    private List<Product> cartProducts(MobileCart cart) {
        List<Product> ps=new ArrayList<>();
        for(var line:cart.getItems()) {
            Product p=products.findById(line.getProductId()).filter(x->x.getStatus()==ProductStatus.ACTIVE)
                    .orElseThrow(()->new IllegalArgumentException("A cart product is no longer available."));
            UserAccount vendor=users.findById(p.getVendorUserId()).orElse(null);
            if(vendor==null||!vendor.isEnabled()||vendor.getRole()!=Role.ROLE_VENDOR||vendor.getVendorStatus()!=VendorStatus.APPROVED)
                throw new IllegalArgumentException("A shop in your cart is not currently available for orders.");
            ps.add(p);
        }
        if(ps.isEmpty()) throw new IllegalArgumentException("Your cart is empty.");
        return ps;
    }
    private void validateAddress(DeliveryQuoteRequest r,VendorProfile profile) {
        if(blank(r.deliveryAddress())||blank(r.deliveryCity())||blank(r.deliveryState())||r.deliveryPinCode()==null||!r.deliveryPinCode().matches("[0-9]{6}"))
            throw new IllegalArgumentException("Enter a complete delivery address and valid 6-digit PIN code.");
        if(!profile.getServiceablePinCodes().contains(r.deliveryPinCode().trim()))
            throw new IllegalArgumentException("This vendor does not deliver to PIN code "+r.deliveryPinCode()+". Choose pickup or another shop.");
    }
    private List<Map<String,Object>> slotOptions(List<String> defs) {
        List<Map<String,Object>> out=new ArrayList<>();
        for(String def:defs==null?List.<String>of():defs) { String[] p=def.split("\\|"); if(p.length==4) out.add(Map.of("key",p[0]+"|"+p[1]+"|"+p[2],"day",p[0],"label",p[1]+" - "+p[2])); }
        return out;
    }
    private String validateSlot(List<String> defs,String key,LocalDate date) {
        for(String def:defs==null?List.<String>of():defs) { String[] p=def.split("\\|"); if(p.length==4) {String candidate=p[0]+"|"+p[1]+"|"+p[2]; if(candidate.equals(key)&&date.getDayOfWeek().name().equals(p[0])) return candidate;}}
        throw new IllegalArgumentException("Choose a time slot configured by the vendor for the selected day.");
    }
    private int slotCapacity(List<String> defs,String key) {
        for(String def:defs==null?List.<String>of():defs) {String[] p=def.split("\\|"); if(p.length==4&&(p[0]+"|"+p[1]+"|"+p[2]).equals(key)) return Integer.parseInt(p[3]);}
        return 0;
    }
    private BigDecimal zero(BigDecimal v){return v==null?BigDecimal.ZERO:v;}
    private String safe(String v){return v==null?"":v;}
    private boolean blank(String v){return v==null||v.isBlank();}
}
