package com.asmj.marketplace.rental;

import com.asmj.marketplace.delivery.GoogleRoutesService;
import com.asmj.marketplace.audit.AuditService;
import com.asmj.marketplace.service.CloudinaryImageService;
import com.asmj.marketplace.notification.NotificationService;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RequestParam;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorStatus;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.Principal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Map;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

/** Mobile rental write endpoints backed by the existing Shoppe rental collections. */
@RestController
@RequestMapping("/api/mobile/rentals")
public class MobileRentalActionsController {
    private final RentalVehicleRepository vehicles;
    private final RentalBookingRepository bookings;
    private final UserAccountRepository users;
    private final GoogleRoutesService routes;
    private final CloudinaryImageService uploads;
    private final AuditService audit;
    private final NotificationService notifications;
    private final RentalSettingsRepository settings;
    public MobileRentalActionsController(RentalVehicleRepository vehicles, RentalBookingRepository bookings,
                                         UserAccountRepository users, GoogleRoutesService routes,
                                         CloudinaryImageService uploads, AuditService audit,
                                         NotificationService notifications, RentalSettingsRepository settings) {
        this.vehicles=vehicles; this.bookings=bookings; this.users=users; this.routes=routes;
        this.uploads=uploads; this.audit=audit; this.notifications=notifications; this.settings=settings;
    }
    public record BookingRequest(String vehicleId, String tripType, String pickupAddress, String pickupPinCode,
        Double pickupLatitude, Double pickupLongitude, String dropAddress, String dropPinCode,
        Double dropLatitude, Double dropLongitude, LocalDate pickupDate, LocalTime pickupTime,
        LocalDate returnDate, LocalTime returnTime, Integer passengers, String customerNote) {}
    public record Decision(String decision, BigDecimal fare, String note) {}
    public record Payment(String method, String utr, BigDecimal amount) {}
    public record Odometer(Integer km, BigDecimal cashReceived) {}
    public record VehicleRequest(String category, String subcategory, String makeModel, String registrationNumber,
        Integer seats, String description, String driverName, String driverMobile, String licenceNumber,
        LocalDate licenceValidUntil, LocalDate insuranceValidUntil, BigDecimal baseFare, BigDecimal perKmRate) {}
    private ResponseStatusException bad(String message) {return new ResponseStatusException(HttpStatus.BAD_REQUEST,message);}
    private UserAccount user(Principal principal, Role role) {
        if(principal==null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        UserAccount u=users.findByEmailIgnoreCase(principal.getName()).filter(UserAccount::isEnabled)
            .orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        if(u.getRole()!=role || (role==Role.ROLE_VENDOR && u.getVendorStatus()!=VendorStatus.APPROVED))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        return u;
    }
    private RentalBooking owned(String id, UserAccount u, boolean customer) {
        return bookings.findById(id).filter(b->u.getId().equals(customer?b.getCustomerUserId():b.getOwnerUserId()))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
    private boolean coordinate(Double v,double min,double max) {return v!=null&&Double.isFinite(v)&&v>=min&&v<=max;}
    private boolean overlaps(RentalBooking candidate) {
        LocalDate start=candidate.getPickupDate(), end=candidate.getReturnDate()==null?start:candidate.getReturnDate();
        return bookings.findByVehicleIdOrderByCreatedAtDesc(candidate.getVehicleId()).stream()
            .filter(b->!b.getId().equals(candidate.getId())&&Set.of("CONFIRMED","IN_PROGRESS").contains(b.getStatus()))
            .anyMatch(b->{LocalDate s=b.getPickupDate(),e=b.getReturnDate()==null?s:b.getReturnDate();
                return s!=null&&e!=null&&!start.isAfter(e)&&!s.isAfter(end);});
    }
    @PostMapping("/customer/bookings")
    public RentalBooking book(@RequestBody BookingRequest r, Principal principal) {
        UserAccount u=user(principal,Role.ROLE_CUSTOMER);
        if(r==null) throw bad("Booking details required.");
        RentalVehicle v=vehicles.findById(r.vehicleId()==null?"":r.vehicleId()).filter(RentalVehicle::isEligible)
            .orElseThrow(()->bad("Vehicle is not available."));
        if(r.tripType()==null||!Set.of("ONE_WAY","ROUND_TRIP").contains(r.tripType())) throw bad("Invalid trip type.");
        if(r.pickupAddress()==null||r.pickupAddress().isBlank()||r.dropAddress()==null||r.dropAddress().isBlank()) throw bad("Pickup and drop addresses are required.");
        if(r.pickupPinCode()==null||!r.pickupPinCode().matches("[0-9]{6}")||r.dropPinCode()==null||!r.dropPinCode().matches("[0-9]{6}")) throw bad("Invalid PIN codes.");
        if(!coordinate(r.pickupLatitude(),-90,90)||!coordinate(r.dropLatitude(),-90,90)||!coordinate(r.pickupLongitude(),-180,180)||!coordinate(r.dropLongitude(),-180,180)) throw bad("Valid map coordinates are required.");
        if(r.pickupDate()==null||!r.pickupDate().isAfter(LocalDate.now(ZoneId.of("Asia/Kolkata")))||r.pickupTime()==null) throw bad("Pickup must be tomorrow or later.");
        if(r.passengers()==null||r.passengers()<1||r.passengers()>v.getSeatingCapacity()) throw bad("Invalid passenger count.");
        if("ROUND_TRIP".equals(r.tripType())&&(r.returnDate()==null||r.returnTime()==null||r.returnDate().isBefore(r.pickupDate())||(r.returnDate().equals(r.pickupDate())&&!r.returnTime().isAfter(r.pickupTime())))) throw bad("Return must be after pickup.");
        BigDecimal distance=routes.drivingDistanceKm(r.pickupLatitude(),r.pickupLongitude(),r.dropLatitude(),r.dropLongitude());
        BigDecimal fare=v.getBaseFare().add(v.getPerKmRate().multiply(distance).multiply("ROUND_TRIP".equals(r.tripType())?new BigDecimal("2"):BigDecimal.ONE)).setScale(2,RoundingMode.HALF_UP);
        RentalBooking b=new RentalBooking(); b.setBookingNumber("RNT-"+UUID.randomUUID().toString().substring(0,8).toUpperCase());
        b.setCustomerUserId(u.getId()); b.setCustomerName(u.getFullName()); b.setCustomerMobile(u.getMobile());
        b.setDriverUserId(v.getAssignedDriverUserId());
        b.setOwnerUserId(v.getOwnerUserId()); b.setVehicleId(v.getId()); b.setVehicleName(v.getMakeModel());
        b.setVehicleCategory(v.getVehicleCategory()); b.setVehicleSubcategory(v.getVehicleSubcategory()); b.setTripType(r.tripType());
        b.setPickupAddress(r.pickupAddress().trim()); b.setPickupPinCode(r.pickupPinCode()); b.setPickupLatitude(r.pickupLatitude()); b.setPickupLongitude(r.pickupLongitude());
        b.setDropAddress(r.dropAddress().trim()); b.setDropPinCode(r.dropPinCode()); b.setDropLatitude(r.dropLatitude()); b.setDropLongitude(r.dropLongitude());
        b.setPickupDate(r.pickupDate()); b.setPickupTime(r.pickupTime()); b.setReturnDate(r.returnDate()); b.setReturnTime(r.returnTime());
        b.setPassengers(r.passengers()); b.setCustomerNote(r.customerNote()); b.setDistanceKm(distance); b.setEstimatedFare(fare);
        return bookings.save(b);
    }
    @PostMapping("/vendor/bookings/{id}/decision")
    public RentalBooking decision(@PathVariable String id,@RequestBody Decision r,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_VENDOR),false);
        if(!"REQUESTED".equals(b.getStatus())) throw bad("Only requested bookings can be decided.");
        if("ACCEPT".equals(r.decision())) {
            if(r.fare()==null||r.fare().signum()<=0||r.fare().compareTo(new BigDecimal("10000000"))>0) throw bad("Invalid fare.");
            if(overlaps(b)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Vehicle already booked.");
            b.setOwnerQuotedFare(r.fare().setScale(2,RoundingMode.HALF_UP)); b.setStatus("QUOTED");
        } else if("REJECT".equals(r.decision())) b.setStatus("REJECTED"); else throw bad("Invalid decision.");
        b.setOwnerResponseNote(r.note()); b.setUpdatedAt(Instant.now()); return bookings.save(b);
    }
    @PostMapping("/customer/bookings/{id}/accept")
    public RentalBooking accept(@PathVariable String id,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_CUSTOMER),true);
        if(!"QUOTED".equals(b.getStatus())) throw bad("No pending quote.");
        if(overlaps(b)) throw new ResponseStatusException(HttpStatus.CONFLICT,"Vehicle no longer available.");
        b.setStatus("CONFIRMED"); b.setUpdatedAt(Instant.now()); return bookings.save(b);
    }
    @PostMapping("/customer/bookings/{id}/cancel")
    public RentalBooking cancel(@PathVariable String id,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_CUSTOMER),true);
        if(!Set.of("REQUESTED","QUOTED","CONFIRMED").contains(b.getStatus())) throw bad("Booking cannot be cancelled.");
        b.setStatus("CANCELLED"); b.setCancelledAt(Instant.now()); b.setUpdatedAt(Instant.now()); return bookings.save(b);
    }
    @PostMapping("/customer/bookings/{id}/payment")
    public RentalBooking payment(@PathVariable String id,@RequestBody Payment r,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_CUSTOMER),true);
        if(!"CONFIRMED".equals(b.getStatus())) throw bad("Accept quote first.");
        if("CASH".equals(r.method())) {b.setPaymentMethod("CASH");b.setPaymentStatus("PAY_ON_TRIP");}
        else if("UPI".equals(r.method())) throw bad("For UPI, use the multipart payment-proof endpoint and attach the screenshot.");
        else throw bad("Choose cash or UPI.");
        b.setUpdatedAt(Instant.now());
        RentalBooking saved=bookings.save(b);
        audit.record(user(principal,Role.ROLE_CUSTOMER).getEmail(),"CUSTOMER","RENTAL_CASH_PAYMENT_SELECTED","RENTAL_BOOKING",id,"Cash payable on trip");
        notifications.notifyUser(b.getOwnerUserId(),"Rental payment preference selected","Customer selected cash payment for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        return saved;
    }
    @PostMapping(value="/customer/bookings/{id}/payment/upi-proof", consumes="multipart/form-data")
    public RentalBooking submitUpiProof(@PathVariable String id, Principal principal,
            @RequestParam String utr, @RequestParam BigDecimal amount, @RequestPart("proof") MultipartFile proof) {
        UserAccount customer=user(principal,Role.ROLE_CUSTOMER);
        RentalBooking b=owned(id,customer,true);
        if(!"CONFIRMED".equals(b.getStatus())) throw bad("Accept the owner quote before payment.");
        if(b.getOwnerQuotedFare()==null || amount==null || amount.compareTo(b.getOwnerQuotedFare())!=0) throw bad("Payment amount must exactly match the owner-confirmed fare.");
        if(utr==null || !utr.trim().matches("[A-Za-z0-9]{8,30}")) throw bad("Enter a valid UTR/reference (8–30 letters or digits).");
        if(proof==null || proof.isEmpty() || proof.getSize()>5*1024*1024) throw bad("Attach a payment screenshot up to 5 MB.");
        String contentType=proof.getContentType()==null?"":proof.getContentType().toLowerCase();
        if(!Set.of("image/jpeg","image/png","image/webp").contains(contentType)) throw bad("Payment proof must be a JPG, PNG or WebP image.");
        if(bookings.findAll().stream().anyMatch(x->!id.equals(x.getId()) && utr.trim().equalsIgnoreCase(x.getPaymentUtr()))) throw bad("This UTR has already been used.");
        Map<String,Object> file=uploads.uploadDocument(proof,"asmj-marketplace/rentals/payment-proofs");
        b.setPaymentMethod("UPI"); b.setAmountPaid(amount.setScale(2,RoundingMode.HALF_UP));
        b.setPaymentUtr(utr.trim()); b.setPaymentProofUrl(String.valueOf(file.get("secure_url")));
        b.setPaymentProofName(proof.getOriginalFilename()); b.setPaymentStatus("PROOF_SUBMITTED"); b.setUpdatedAt(Instant.now());
        RentalBooking saved=bookings.save(b);
        audit.record(customer.getEmail(),"CUSTOMER","RENTAL_PAYMENT_SUBMITTED","RENTAL_BOOKING",id,"UPI proof submitted");
        notifications.notifyUser(b.getOwnerUserId(),"UPI payment proof submitted","Review the UPI proof for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        return saved;
    }

    @PostMapping("/vendor/bookings/{id}/payment/verify")
    public RentalBooking verify(@PathVariable String id,@RequestBody Decision r,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_VENDOR),false);
        if(!"PROOF_SUBMITTED".equals(b.getPaymentStatus())) throw bad("No proof awaiting review.");
        if("VERIFY".equals(r.decision())) b.setPaymentStatus("VERIFIED");
        else if("REJECT".equals(r.decision())) {b.setPaymentStatus("REJECTED");b.setPaymentReviewNote(r.note());}
        else throw bad("Invalid decision.");
        b.setUpdatedAt(Instant.now()); RentalBooking saved=bookings.save(b);
        UserAccount owner=user(principal,Role.ROLE_VENDOR);
        audit.record(owner.getEmail(),"VENDOR","RENTAL_PAYMENT_"+b.getPaymentStatus(),"RENTAL_BOOKING",id,b.getBookingNumber());
        notifications.notifyUser(b.getCustomerUserId(),"Rental payment review updated","Your UPI payment was "+b.getPaymentStatus().toLowerCase()+" for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        return saved;
    }
    @PostMapping("/vendor/bookings/{id}/trip/start")
    public RentalBooking start(@PathVariable String id,@RequestBody Odometer r,Principal principal) {
        RentalBooking b=owned(id,user(principal,Role.ROLE_VENDOR),false);
        if(!"CONFIRMED".equals(b.getStatus())||r.km()==null||r.km()<1) throw bad("Invalid trip start.");
        if("UPI".equals(b.getPaymentMethod())&&!"VERIFIED".equals(b.getPaymentStatus())) throw bad("Verify UPI first.");
        b.setStartOdometerKm(r.km());b.setStatus("IN_PROGRESS");b.setUpdatedAt(Instant.now());return bookings.save(b);
    }
    @PostMapping("/vendor/bookings/{id}/trip/complete")
    public RentalBooking complete(@PathVariable String id,@RequestBody Odometer r,Principal principal) {
        UserAccount owner=user(principal,Role.ROLE_VENDOR);
        RentalBooking b=owned(id,owner,false);
        if(!"IN_PROGRESS".equals(b.getStatus())||b.getStartOdometerKm()==null||r.km()==null||r.km()<=b.getStartOdometerKm()) throw bad("Invalid final odometer.");
        if("CASH".equals(b.getPaymentMethod())) {
            if(r.cashReceived()==null||b.getOwnerQuotedFare()==null||r.cashReceived().compareTo(b.getOwnerQuotedFare())!=0) throw bad("Cash received must equal quoted fare.");
            b.setAmountPaid(r.cashReceived().setScale(2,RoundingMode.HALF_UP)); b.setPaymentStatus("VERIFIED");
        }
        if(!"VERIFIED".equals(b.getPaymentStatus())) throw bad("Payment not verified.");
        RentalSettings cfg=settings.findById("default").orElseGet(RentalSettings::new);
        BigDecimal rate=cfg.getCommissionRatePercent()==null?new BigDecimal("5.00"):cfg.getCommissionRatePercent();
        BigDecimal paid=b.getAmountPaid()==null?BigDecimal.ZERO:b.getAmountPaid();
        b.setEndOdometerKm(r.km()); b.setPlatformCommissionRate(rate);
        b.setPlatformCommissionAmount(paid.multiply(rate).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP));
        b.setCommissionStatus(b.getPlatformCommissionAmount().signum()>0?"DUE":"NOT_DUE");
        b.setStatus("COMPLETED"); b.setCompletedAt(Instant.now()); b.setUpdatedAt(Instant.now());
        RentalBooking saved=bookings.save(b);
        audit.record(owner.getEmail(),"VENDOR","RENTAL_TRIP_COMPLETED","RENTAL_BOOKING",id,"Odometer "+b.getStartOdometerKm()+" to "+r.km()+"; commission ₹"+b.getPlatformCommissionAmount());
        notifications.notifyUser(owner.getId(),"Rental trip completed","Commission due: ₹"+b.getPlatformCommissionAmount()+" for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        notifications.notifyAdmins("Rental trip completed","Booking "+b.getBookingNumber()+" completed; commission ₹"+b.getPlatformCommissionAmount()+".","RENTAL_BOOKING",id);
        return saved;
    }

    @PostMapping(value="/vendor/bookings/{id}/commission/proof", consumes="multipart/form-data")
    public RentalBooking submitCommission(@PathVariable String id, Principal principal,
            @RequestParam String utr, @RequestPart("proof") MultipartFile proof) {
        UserAccount owner=user(principal,Role.ROLE_VENDOR); RentalBooking b=owned(id,owner,false);
        if(!"DUE".equals(b.getCommissionStatus())) throw bad("No commission is due for this booking.");
        if(utr==null||!utr.trim().matches("[A-Za-z0-9]{8,30}")) throw bad("Enter a valid commission UTR/reference.");
        if(proof==null||proof.isEmpty()||proof.getSize()>5*1024*1024) throw bad("Attach a commission payment screenshot up to 5 MB.");
        Map<String,Object> file=uploads.uploadDocument(proof,"asmj-marketplace/rentals/commission-proofs");
        b.setCommissionPaymentUtr(utr.trim()); b.setCommissionPaymentProofUrl(String.valueOf(file.get("secure_url")));
        b.setCommissionStatus("SUBMITTED"); b.setUpdatedAt(Instant.now()); RentalBooking saved=bookings.save(b);
        audit.record(owner.getEmail(),"VENDOR","RENTAL_COMMISSION_SUBMITTED","RENTAL_BOOKING",id,utr);
        notifications.notifyAdmins("Rental commission proof submitted","Vendor submitted commission proof for "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        return saved;
    }

    @PostMapping(value="/vendor/vehicles", consumes="multipart/form-data")
    public RentalVehicle onboardVehicle(Principal principal,
            @RequestParam String category, @RequestParam(required=false) String subcategory,
            @RequestParam String makeModel, @RequestParam String registrationNumber,
            @RequestParam Integer seats, @RequestParam(required=false) String description,
            @RequestParam String driverName, @RequestParam String driverMobile,
            @RequestParam String licenceNumber, @RequestParam LocalDate licenceValidUntil,
            @RequestParam LocalDate insuranceValidUntil, @RequestParam BigDecimal baseFare,
            @RequestParam BigDecimal perKmRate, @RequestPart("vehiclePhoto") MultipartFile vehiclePhoto,
            @RequestPart("licenceDocument") MultipartFile licenceDocument,
            @RequestPart("insuranceDocument") MultipartFile insuranceDocument) {
        UserAccount owner=user(principal,Role.ROLE_VENDOR);
        if(category.isBlank()||makeModel.isBlank()||registrationNumber.isBlank()||seats<1||seats>60) throw bad("Enter valid vehicle details.");
        if(driverName.isBlank()||driverMobile.replaceAll("\\D","").length()<10||licenceNumber.isBlank()) throw bad("Enter valid driver details.");
        if(licenceValidUntil.isBefore(LocalDate.now())||insuranceValidUntil.isBefore(LocalDate.now())) throw bad("Driver licence and insurance must be currently valid.");
        if(baseFare==null||perKmRate==null||baseFare.signum()<0||perKmRate.signum()<0) throw bad("Enter valid fare rates.");
        validateUpload(vehiclePhoto,"Vehicle photo"); validateUpload(licenceDocument,"Driving licence"); validateUpload(insuranceDocument,"Insurance document");
        RentalVehicle v=new RentalVehicle(); v.setOwnerUserId(owner.getId()); v.setOwnerName(owner.getFullName());
        v.setVehicleCategory(category.trim()); v.setVehicleSubcategory(subcategory); v.setMakeModel(makeModel.trim());
        v.setRegistrationNumber(registrationNumber.trim().toUpperCase()); v.setSeatingCapacity(seats); v.setDescription(description);
        v.setDriverName(driverName.trim()); v.setDriverMobile(driverMobile.trim()); v.setDriverLicenceNumber(licenceNumber.trim());
        v.setDriverLicenceValidUntil(licenceValidUntil); v.setInsuranceValidUntil(insuranceValidUntil);
        v.setBaseFare(baseFare); v.setPerKmRate(perKmRate); v.setStatus("PENDING");
        v.setImageUrl(String.valueOf(uploads.uploadDocument(vehiclePhoto,"asmj-marketplace/rentals/vehicles").get("secure_url")));
        v.setDriverLicenceDocumentUrl(String.valueOf(uploads.uploadDocument(licenceDocument,"asmj-marketplace/rentals/driver-licences").get("secure_url")));
        v.setInsuranceDocumentUrl(String.valueOf(uploads.uploadDocument(insuranceDocument,"asmj-marketplace/rentals/insurance").get("secure_url")));
        RentalVehicle saved=vehicles.save(v);
        audit.record(owner.getEmail(),"VENDOR","RENTAL_VEHICLE_SUBMITTED","RENTAL_VEHICLE",saved.getId(),saved.getMakeModel()+" submitted for approval");
        notifications.notifyAdmins("Vehicle submitted for approval",owner.getFullName()+" submitted "+saved.getMakeModel()+" for rental approval.","RENTAL_VEHICLE",saved.getId());
        return saved;
    }

    private void validateUpload(MultipartFile file,String label) {
        if(file==null||file.isEmpty()||file.getSize()>8*1024*1024) throw bad(label+" is required and must be no larger than 8 MB.");
        String type=file.getContentType()==null?"":file.getContentType().toLowerCase();
        if(!Set.of("image/jpeg","image/png","image/webp","application/pdf").contains(type)) throw bad(label+" must be JPG, PNG, WebP or PDF.");
    }

    @GetMapping("/notifications")
    public List<?> notifications(Principal principal) {
        UserAccount u=users.findByEmailIgnoreCase(principal.getName()).filter(UserAccount::isEnabled).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        return notifications.recent(u.getId());
    }

    @PostMapping("/notifications/{id}/read")
    public Map<String,String> markNotificationRead(@PathVariable String id,Principal principal) {
        UserAccount u=users.findByEmailIgnoreCase(principal.getName()).filter(UserAccount::isEnabled).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED));
        notifications.markRead(notifications.owned(id,u.getId())); return Map.of("status","READ");
    }

    @PostMapping("/admin/bookings/{id}/commission/verify")
    public RentalBooking verifyCommission(@PathVariable String id, Principal principal) {
        UserAccount admin=user(principal,Role.ROLE_ADMIN); RentalBooking b=bookings.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND));
        if(!"SUBMITTED".equals(b.getCommissionStatus())) throw bad("No commission proof is awaiting verification.");
        b.setCommissionStatus("PAID"); b.setUpdatedAt(Instant.now()); RentalBooking saved=bookings.save(b);
        audit.record(admin.getEmail(),"ADMIN","RENTAL_COMMISSION_VERIFIED","RENTAL_BOOKING",id,b.getCommissionPaymentUtr());
        notifications.notifyUser(b.getOwnerUserId(),"Rental commission verified","Commission payment verified for booking "+b.getBookingNumber()+".","RENTAL_BOOKING",id);
        return saved;
    }

}
