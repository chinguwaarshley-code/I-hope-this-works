package com.sneakylink.dto;

import com.sneakylink.model.UserRole;
import jakarta.validation.constraints.NotNull;

public record AuthRequest(
        String displayName,
        @NotNull UserRole role,
        String managerPasscode
) {}
