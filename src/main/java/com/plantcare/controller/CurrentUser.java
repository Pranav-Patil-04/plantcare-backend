package com.plantcare.controller;

import com.plantcare.exception.ApiException;
import com.plantcare.model.User;
import com.plantcare.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/** Resolves the logged-in User document from the Spring Security Authentication. */
@Component
public class CurrentUser {
    private final UserRepository users;

    public CurrentUser(UserRepository users) {
        this.users = users;
    }

    public User require(Authentication auth) {
        if (auth == null) throw ApiException.unauthorized("Please log in");
        return users.findByEmailIgnoreCase(auth.getName())
                .orElseThrow(() -> ApiException.unauthorized("Please log in"));
    }
}
