package com.plantcare.config;

import java.util.List;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

/** Logged-in principal; carries the display name so pages don't need a DB lookup per request. */
public class AppUserDetails extends User {
    private static final long serialVersionUID = 1L;

    private final String displayName;

    public AppUserDetails(String email, String passwordHash, String displayName) {
        super(email, passwordHash, List.of(new SimpleGrantedAuthority("ROLE_USER")));
        this.displayName = displayName;
    }

    public String getDisplayName() { return displayName; }
}
