package com.asmj.marketplace.mobile.dto;

import com.asmj.marketplace.product.Product;
import com.asmj.marketplace.model.VendorProfile;
import java.math.BigDecimal;

public record MobileProductDetailResponse(
        String id, String name, String description, String categoryId, String categoryName,
        String subcategoryName, BigDecimal price, Integer stockQuantity, String imageUrl,
        boolean homeDelivery, boolean pickupFromShop, Shop shop
) {
    public record Shop(String name, String description, String addressLine, String city,
                       String state, String pinCode, boolean homeDelivery, boolean pickupFromShop,
                       BigDecimal deliveryCharge, boolean distanceBasedDeliveryEnabled,
                       BigDecimal freeDeliveryDistanceKm, BigDecimal extraDeliveryRatePerKm) {}

    public static MobileProductDetailResponse from(Product p, VendorProfile v) {
        Shop shop = v == null ? null : new Shop(v.getBusinessName(), v.getBusinessDescription(),
                v.getAddressLine(), v.getCity(), v.getState(), v.getPinCode(),
                v.isHomeDelivery(), v.isPickupFromShop(), v.getDeliveryCharge(),
                v.isDistanceBasedDeliveryEnabled(), v.getFreeDeliveryDistanceKm(), v.getExtraDeliveryRatePerKm());
        return new MobileProductDetailResponse(p.getId(), p.getName(), p.getDescription(),
                p.getCategoryId(), p.getCategoryName(), p.getSubcategoryName(), p.getPrice(),
                p.getStockQuantity(), p.getImageUrl(), p.isHomeDelivery(), p.isPickupFromShop(), shop);
    }
}
