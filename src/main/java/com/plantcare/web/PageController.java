package com.plantcare.web;

import com.plantcare.controller.CurrentUser;
import com.plantcare.dto.CartResponse;
import com.plantcare.dto.CheckoutRequest;
import com.plantcare.dto.OrderResponse;
import com.plantcare.dto.SignupRequest;
import com.plantcare.exception.ApiException;
import com.plantcare.model.Order;
import com.plantcare.model.Product;
import com.plantcare.model.Shipping;
import com.plantcare.model.User;
import com.plantcare.repository.UserRepository;
import com.plantcare.service.CartService;
import com.plantcare.service.IndianStates;
import com.plantcare.service.OrderService;
import com.plantcare.service.ProductService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import java.net.URI;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** The website pages. Same URLs as the old Express app; login/logout are handled by Spring Security. */
@Controller
public class PageController {
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("EEE MMM dd yyyy", Locale.ENGLISH).withZone(ZoneId.of("Asia/Kolkata"));

    private final ProductService products;
    private final CartService carts;
    private final OrderService orders;
    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUser currentUser;

    public PageController(ProductService products, CartService carts, OrderService orders,
                          UserRepository users, PasswordEncoder encoder, CurrentUser currentUser) {
        this.products = products;
        this.carts = carts;
        this.orders = orders;
        this.users = users;
        this.encoder = encoder;
        this.currentUser = currentUser;
    }

    /** What order pages need on top of the order itself. */
    public record OrderView(OrderResponse order, String date, String address) {}

    // ------------------------------------------------------------ simple pages
    @GetMapping("/")
    public String home() { return "index"; }

    @GetMapping("/scan")
    public String scan() { return "scan"; }

    @GetMapping("/about")
    public String about() { return "about"; }

    // ------------------------------------------------------------ login / signup
    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/signup")
    public String signupForm() { return "signup"; }

    @PostMapping("/signup")
    public String signup(@Valid @ModelAttribute("form") SignupRequest form, BindingResult result,
                         Model model, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("error", result.getAllErrors().get(0).getDefaultMessage());
            return "signup";
        }
        String email = form.email().trim().toLowerCase(Locale.ROOT);
        try {
            if (users.existsByEmailIgnoreCase(email)) throw new DuplicateKeyException("exists");
            users.save(new User(form.name().trim(), email, encoder.encode(form.password())));
        } catch (DuplicateKeyException e) {
            model.addAttribute("error", "This email is already registered. Please log in.");
            return "signup";
        }
        redirect.addFlashAttribute("flash", "Account created. Please log in.");
        return "redirect:/login";
    }

    // ------------------------------------------------------------ shop
    @GetMapping("/shop")
    public String shop(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("products", products.search(q));
        model.addAttribute("q", q == null ? "" : q.trim());
        return "shop";
    }

    // ------------------------------------------------------------ cart
    @GetMapping("/cart")
    public String cart(HttpSession session, Model model) {
        model.addAttribute("cart", carts.view(session));
        return "cart";
    }

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable String id, HttpSession session,
                            HttpServletRequest request, RedirectAttributes redirect) {
        try {
            Product p = products.get(id);
            carts.add(session, id, 1);
            redirect.addFlashAttribute("flash", p.getName() + " added to cart");
        } catch (ApiException e) {
            return "redirect:/shop";
        }
        return "redirect:" + backTo(request);
    }

    @PostMapping("/cart/update/{id}")
    public String updateCart(@PathVariable String id, @RequestParam String action, HttpSession session) {
        try {
            carts.update(session, id, action);
        } catch (ApiException ignored) {
            // item already gone or bad action: just show the cart again
        }
        return "redirect:/cart";
    }

    // ------------------------------------------------------------ checkout / orders (login required)
    @GetMapping("/checkout")
    public String checkout(HttpSession session, Model model) {
        CartResponse cart = carts.view(session);
        if (cart.items().isEmpty()) return "redirect:/cart";
        model.addAttribute("cart", cart);
        model.addAttribute("states", IndianStates.all());
        return "checkout";
    }

    @PostMapping("/order")
    public String placeOrder(@Valid @ModelAttribute("form") CheckoutRequest form, BindingResult result,
                             Authentication auth, HttpSession session, Model model) {
        User user = currentUser.require(auth);
        String error;
        if (result.hasErrors()) {
            error = result.getAllErrors().get(0).getDefaultMessage();
        } else {
            try {
                Order order = orders.place(user, form, carts.cart(session));
                return "redirect:/order-success/" + order.getId();
            } catch (ApiException e) {
                error = e.getMessage();
            }
        }
        CartResponse cart = carts.view(session);
        if (cart.items().isEmpty()) return "redirect:/cart";
        model.addAttribute("cart", cart);
        model.addAttribute("states", IndianStates.all());
        model.addAttribute("error", error);
        return "checkout";
    }

    @GetMapping("/order-success/{id}")
    public String orderSuccess(@PathVariable String id, Authentication auth, Model model) {
        try {
            Order order = orders.getOwned(currentUser.require(auth), id);
            model.addAttribute("view", view(order));
            return "order-success";
        } catch (ApiException e) {
            return "redirect:/shop";
        }
    }

    @GetMapping("/my-orders")
    public String myOrders(Authentication auth, Model model) {
        List<OrderView> views = orders.forUser(currentUser.require(auth)).stream().map(this::view).toList();
        model.addAttribute("orders", views);
        return "my-orders";
    }

    // ------------------------------------------------------------ helpers
    private OrderView view(Order o) {
        return new OrderView(OrderResponse.from(o), DATE.format(o.getCreatedAt()), address(o));
    }

    /** Same text as the old order-success page (falls back to the legacy single-line address). */
    private static String address(Order o) {
        Shipping s = o.getShipping();
        if (s == null || s.line1() == null) return o.getAddress() == null ? "" : o.getAddress();
        StringBuilder sb = new StringBuilder(s.line1());
        if (s.line2() != null && !s.line2().isBlank()) sb.append(", ").append(s.line2());
        if (s.landmark() != null && !s.landmark().isBlank()) sb.append(" (near ").append(s.landmark()).append(")");
        sb.append(", ").append(s.city()).append(", ").append(s.state()).append(" - ").append(s.pincode());
        return sb.toString();
    }

    /** Back to the page the user came from, but only if it is on this same site. */
    private static String backTo(HttpServletRequest request) {
        String ref = request.getHeader("Referer");
        if (ref == null) return "/shop";
        try {
            URI u = URI.create(ref);
            if (u.getHost() != null && u.getHost().equalsIgnoreCase(request.getServerName())) {
                String path = u.getRawPath() == null || u.getRawPath().isEmpty() ? "/" : u.getRawPath();
                if (!path.startsWith("/") || path.startsWith("//")) return "/shop";
                return u.getRawQuery() == null ? path : path + "?" + u.getRawQuery();
            }
        } catch (IllegalArgumentException ignored) {
            // malformed Referer
        }
        return "/shop";
    }
}
