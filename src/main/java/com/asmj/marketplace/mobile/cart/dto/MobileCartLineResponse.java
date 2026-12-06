package com.asmj.marketplace.mobile.cart.dto;

import java.math.BigDecimal;

public record MobileCartLineResponse(
        String productId, String productName, String imageUrl, String categoryName,
        BigDecimal unitPrice, int quantity, BigDecimal lineTotal, int availableStock
) {}
