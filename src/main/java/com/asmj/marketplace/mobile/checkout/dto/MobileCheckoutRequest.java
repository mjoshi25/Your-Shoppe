package com.asmj.marketplace.mobile.checkout.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MobileCheckoutRequest(
    @NotBlank String fulfilmentMethod,
    @NotBlank String paymentMethod,
    String deliveryAddress,
    String deliveryCity,
    String deliveryState,
    String deliveryPinCode,
    Double deliveryLatitude,
    Double deliveryLongitude,
    @Size(max=500) String customerNote,
    @NotBlank String requestedDate,
    @NotBlank String requestedSlotKey
) {}
