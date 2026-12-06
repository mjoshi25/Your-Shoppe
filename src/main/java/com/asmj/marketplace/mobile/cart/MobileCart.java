package com.asmj.marketplace.mobile.cart;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "mobile_carts")
public class MobileCart {
    @Id private String id;
    @Indexed(unique = true) private String customerUserId;
    private String vendorUserId;
    private List<MobileCartLine> items = new ArrayList<>();
    private Instant createdAt = Instant.now();
    private Instant updatedAt = Instant.now();

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCustomerUserId() { return customerUserId; }
    public void setCustomerUserId(String customerUserId) { this.customerUserId = customerUserId; }
    public String getVendorUserId() { return vendorUserId; }
    public void setVendorUserId(String vendorUserId) { this.vendorUserId = vendorUserId; }
    public List<MobileCartLine> getItems() { return items == null ? new ArrayList<>() : items; }
    public void setItems(List<MobileCartLine> items) { this.items = items == null ? new ArrayList<>() : items; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
