package com.plantcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Field names match the old checkout form. */
public record CheckoutRequest(
        @NotBlank(message = "Full name is required") @Size(max = 100) String name,
        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "[6-9][0-9]{9}", message = "Enter a valid 10-digit mobile number") String phone,
        @NotBlank(message = "Address is required") @Size(max = 200) String line1,
        @Size(max = 200) String line2,
        @Size(max = 100) String landmark,
        @NotBlank(message = "City is required") @Size(max = 80) String city,
        @NotBlank(message = "State is required") String state,
        @NotBlank(message = "PIN code is required")
        @Pattern(regexp = "[1-9][0-9]{5}", message = "Enter a valid 6-digit PIN code") String pincode,
        @Pattern(regexp = "Cash on Delivery|UPI \\(demo\\)|Card \\(demo\\)",
                message = "Unsupported payment method") String paymentMethod) {

    public String paymentMethodOrDefault() {
        return paymentMethod == null || paymentMethod.isBlank() ? "Cash on Delivery" : paymentMethod;
    }
}
