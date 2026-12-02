package com.sneakylink.dto;

import com.sneakylink.model.FulfillmentMethod;
import jakarta.validation.constraints.*;

public record CheckoutRequest(
        @NotBlank String customerName,
        @NotBlank @Email String customerEmail,
        String shippingAddress,
        String city,
        String postalCode,
        @NotNull FulfillmentMethod fulfillmentMethod,
        String pickupStore,
        @NotBlank String fulfillmentSchedule,
        @NotBlank String paymentMethod,
        @NotBlank String paymentReference
) {}
