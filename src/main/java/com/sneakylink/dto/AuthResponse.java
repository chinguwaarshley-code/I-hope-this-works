package com.sneakylink.dto;

import com.sneakylink.model.UserRole;

public record AuthResponse(
        boolean authenticated,
        String displayName,
        UserRole role,
        String message
) {}
