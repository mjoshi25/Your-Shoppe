package com.asmj.marketplace.mobile.checkout.dto;

import jakarta.validation.constraints.NotBlank;

public record DeliveryQuoteRequest(
    @NotBlank String deliveryAddress,
    @NotBlank String deliveryCity,
    @NotBlank String deliveryState,
    @NotBlank String deliveryPinCode,
    Double deliveryLatitude,
    Double deliveryLongitude
) {}
