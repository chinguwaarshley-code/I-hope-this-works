package com.sneakylink.dto;

import com.sneakylink.model.FeedbackType;
import jakarta.validation.constraints.*;

public record FeedbackCreateRequest(
        @NotBlank String authorName,
        @NotNull FeedbackType feedbackType,
        @Min(1) @Max(5) Integer rating,
        @NotBlank String title,
        @NotBlank String message,
        Long shoeId
) {}
