package com.asmj.marketplace.mobile.cart;

import com.asmj.marketplace.mobile.cart.dto.*;
import com.asmj.marketplace.model.Role;
import com.asmj.marketplace.model.UserAccount;
import com.asmj.marketplace.model.VendorStatus;
import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.product.ProductRepository;
import com.asmj.marketplace.product.ProductStatus;
import com.asmj.marketplace.repository.UserAccountRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MobileCartService {
    private final MobileCartRepository carts;
    private final ProductRepository products;
    private final UserAccountRepository users;

    public MobileCartService(MobileCartRepository carts, ProductRepository products, UserAccountRepository users) {
        this.carts = carts; this.products = products; this.users = users;
    }

    public MobileCartResponse get(String email) {
        UserAccount customer = customer(email);
        MobileCart cart = carts.findByCustomerUserId(customer.getId()).orElse(null);
        return response(cart);
    }

    public MobileCartResponse add(String email, String productId, int quantity) {
        if (quantity < 1 || quantity > 50) throw new IllegalArgumentException("Choose a quantity from 1 to 50.");
        UserAccount customer = customer(email);
        Product product = availableProduct(productId);
        MobileCart cart = carts.findByCustomerUserId(customer.getId()).orElseGet(() -> {
            MobileCart c = new MobileCart(); c.setCustomerUserId(customer.getId()); return c;
        });
        if (cart.getVendorUserId() != null && !cart.getVendorUserId().equals(product.getVendorUserId())) {
            throw new IllegalArgumentException("Your cart contains products from another shop. Complete the current order or clear your cart before shopping from another vendor.");
        }
        int current = cart.getItems().stream().filter(i -> productId.equals(i.getProductId())).mapToInt(MobileCartLine::getQuantity).findFirst().orElse(0);
        int next = current + quantity;
        checkStock(product, next);
        if (current == 0) cart.getItems().add(new MobileCartLine(productId, next));
        else cart.getItems().stream().filter(i -> productId.equals(i.getProductId())).findFirst().orElseThrow().setQuantity(next);
        cart.setVendorUserId(product.getVendorUserId());
        cart.setUpdatedAt(Instant.now());
        carts.save(cart);
        return response(cart);
    }

    public MobileCartResponse update(String email, String productId, int quantity) {
        if (quantity < 1 || quantity > 50) throw new IllegalArgumentException("Choose a quantity from 1 to 50.");
        UserAccount customer = customer(email);
        MobileCart cart = carts.findByCustomerUserId(customer.getId()).orElseThrow(() -> new IllegalArgumentException("Your cart is empty."));
        MobileCartLine line = cart.getItems().stream().filter(i -> productId.equals(i.getProductId())).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("This product is not in your cart."));
        Product product = availableProduct(productId);
        checkStock(product, quantity);
        line.setQuantity(quantity);
        cart.setUpdatedAt(Instant.now());
        carts.save(cart);
        return response(cart);
    }

    public MobileCartResponse remove(String email, String productId) {
        UserAccount customer = customer(email);
        MobileCart cart = carts.findByCustomerUserId(customer.getId()).orElse(null);
        if (cart != null) {
            cart.getItems().removeIf(i -> productId.equals(i.getProductId()));
            if (cart.getItems().isEmpty()) { carts.delete(cart); return response(null); }
            cart.setUpdatedAt(Instant.now());
            carts.save(cart);
        }
        return response(cart);
    }

    public void clear(String email) {
        UserAccount customer = customer(email);
        carts.deleteByCustomerUserId(customer.getId());
    }

    private UserAccount customer(String email) {
        UserAccount u = users.findByEmailIgnoreCase(email).orElseThrow(() -> new IllegalArgumentException("Account not found."));
        if (!u.isEnabled() || u.getRole() != Role.ROLE_CUSTOMER) throw new IllegalArgumentException("Only active customer accounts can use the shopping cart.");
        return u;
    }

    private Product availableProduct(String id) {
        Product p = products.findById(id).filter(x -> x.getStatus() == ProductStatus.ACTIVE)
                .orElseThrow(() -> new IllegalArgumentException("This product is no longer available."));
        UserAccount vendor = users.findById(p.getVendorUserId()).orElse(null);
        if (vendor == null || !vendor.isEnabled() || vendor.getRole() != Role.ROLE_VENDOR || vendor.getVendorStatus() != VendorStatus.APPROVED)
            throw new IllegalArgumentException("This shop is not currently available for orders.");
        return p;
    }

    private void checkStock(Product p, int quantity) {
        if (p.getStockQuantity() == null || quantity > p.getStockQuantity())
            throw new IllegalArgumentException("Requested quantity exceeds available stock.");
    }

    private MobileCartResponse response(MobileCart cart) {
        if (cart == null || cart.getItems().isEmpty())
            return new MobileCartResponse(null, null, List.of(), 0, BigDecimal.ZERO, "Your cart is empty.");
        List<MobileCartLineResponse> rows = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        int count = 0;
        String vendorName = null;
        for (MobileCartLine line : cart.getItems()) {
            Product p = products.findById(line.getProductId()).filter(x -> x.getStatus() == ProductStatus.ACTIVE).orElse(null);
            if (p == null) continue;
            BigDecimal unit = p.getPrice() == null ? BigDecimal.ZERO : p.getPrice();
            BigDecimal total = unit.multiply(BigDecimal.valueOf(line.getQuantity()));
            subtotal = subtotal.add(total); count += line.getQuantity(); vendorName = p.getVendorName();
            rows.add(new MobileCartLineResponse(p.getId(), p.getName(), p.getImageUrl(), p.getCategoryName(), unit,
                    line.getQuantity(), total, p.getStockQuantity() == null ? 0 : p.getStockQuantity()));
        }
        return new MobileCartResponse(cart.getVendorUserId(), vendorName, rows, count, subtotal, rows.isEmpty() ? "Your cart is empty." : "Prices and stock are refreshed from the marketplace.");
    }
}
