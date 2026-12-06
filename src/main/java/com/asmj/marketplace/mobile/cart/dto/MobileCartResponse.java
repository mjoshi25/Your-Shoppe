package com.asmj.marketplace.mobile.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record MobileCartResponse(
        String vendorUserId, String vendorName, List<MobileCartLineResponse> items,
        int itemCount, BigDecimal subtotal, String message
) {}
