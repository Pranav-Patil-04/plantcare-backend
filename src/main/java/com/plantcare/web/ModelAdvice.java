package com.plantcare.web;

import com.plantcare.cart.Cart;
import com.plantcare.cart.CartLine;
import com.plantcare.config.AppUserDetails;
import com.plantcare.service.CartService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Values the navbar needs on every page (replaces res.locals in app.js). */
@ControllerAdvice(basePackages = "com.plantcare.web")
public class ModelAdvice {

    @ModelAttribute("currentUser")
    public String currentUser(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof AppUserDetails d) return d.getDisplayName();
        return null;
    }

    @ModelAttribute("cartCount")
    public int cartCount(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return 0;
        Object cart = session.getAttribute(CartService.SESSION_KEY);
        if (cart instanceof Cart c) return c.lines().stream().mapToInt(CartLine::getQty).sum();
        return 0;
    }
}
