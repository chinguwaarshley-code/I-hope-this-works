package com.sneakylink.service;

import com.sneakylink.dto.AuthRequest;
import com.sneakylink.dto.AuthResponse;
import com.sneakylink.model.UserRole;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    public static final String SESSION_ROLE_KEY = "SNEAKYLINK_ROLE";
    public static final String SESSION_NAME_KEY = "SNEAKYLINK_DISPLAY_NAME";

    private final String managerPasscode;

    public AuthService(@Value("${sneakylink.security.manager-passcode:SL-MGR-2026!}") String managerPasscode) {
        this.managerPasscode = managerPasscode;
    }

    public AuthResponse authenticate(AuthRequest request, HttpSession session) {
        String cleanName = (request.displayName() == null || request.displayName().isBlank())
                ? (request.role() == UserRole.MANAGER ? "Store Manager" : "Sneakerhead Guest")
                : request.displayName().trim();

        if (request.role() == UserRole.MANAGER) {
            if (request.managerPasscode() == null || !managerPasscode.equals(request.managerPasscode().trim())) {
                return new AuthResponse(false, cleanName, UserRole.MANAGER,
                        "Invalid manager passcode. Access to the backend inventory portal is restricted.");
            }
            session.setAttribute(SESSION_ROLE_KEY, UserRole.MANAGER);
            session.setAttribute(SESSION_NAME_KEY, cleanName);
            return new AuthResponse(true, cleanName, UserRole.MANAGER,
                    "Manager credentials verified. Backend inventory access granted.");
        }

        session.setAttribute(SESSION_ROLE_KEY, UserRole.CUSTOMER);
        session.setAttribute(SESSION_NAME_KEY, cleanName);
        return new AuthResponse(true, cleanName, UserRole.CUSTOMER,
                "Welcome to SneakyLink. Proceeding directly to the footwear storefront.");
    }

    public AuthResponse currentSession(HttpSession session) {
        Object roleObj = session.getAttribute(SESSION_ROLE_KEY);
        Object nameObj = session.getAttribute(SESSION_NAME_KEY);
        if (roleObj instanceof UserRole role) {
            String name = nameObj != null ? nameObj.toString() : role.name();
            return new AuthResponse(true, name, role, "Active session");
        }
        session.setAttribute(SESSION_ROLE_KEY, UserRole.CUSTOMER);
        session.setAttribute(SESSION_NAME_KEY, "Sneakerhead Guest");
        return new AuthResponse(true, "Sneakerhead Guest", UserRole.CUSTOMER, "Default customer storefront session");
    }

    public boolean isManager(HttpSession session) {
        return session.getAttribute(SESSION_ROLE_KEY) == UserRole.MANAGER;
    }

    public void logout(HttpSession session) {
        session.invalidate();
    }
}
