package com.asmj.marketplace.mobile.dto;

import com.asmj.marketplace.product.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record MobileProductResponse(
        String id,
        String name,
        String description,
        String categoryId,
        String categoryName,
        String subcategoryName,
        BigDecimal price,
        Integer stockQuantity,
        String imageUrl,
        String vendorName,
        boolean homeDelivery,
        boolean pickupFromShop,
        Instant createdAt
) {
    public static MobileProductResponse from(Product product) {
        return new MobileProductResponse(
                product.getId(), product.getName(), product.getDescription(),
                product.getCategoryId(), product.getCategoryName(), product.getSubcategoryName(),
                product.getPrice(), product.getStockQuantity(), product.getImageUrl(),
                product.getVendorName(), product.isHomeDelivery(), product.isPickupFromShop(),
                product.getCreatedAt()
        );
    }
}
