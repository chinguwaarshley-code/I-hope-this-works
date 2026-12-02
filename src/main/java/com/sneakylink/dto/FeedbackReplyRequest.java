package com.sneakylink.dto;

import jakarta.validation.constraints.NotBlank;

public record FeedbackReplyRequest(
        @NotBlank String managerReply
) {}
