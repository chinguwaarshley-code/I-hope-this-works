package com.sneakylink.dto;

import com.sneakylink.model.FulfillmentMethod;
import java.math.BigDecimal;

public record FulfillmentOptionDto(
        FulfillmentMethod method,
        String code,
        String label,
        String scheduleWindow,
        String locationDetail,
        BigDecimal fee
) {}
