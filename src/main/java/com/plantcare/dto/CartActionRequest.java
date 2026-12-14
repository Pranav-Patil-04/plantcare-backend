package com.plantcare.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/** Same actions as the old cart page: inc, dec, remove. */
public record CartActionRequest(
        @NotBlank(message = "action is required")
        @Pattern(regexp = "inc|dec|remove", message = "action must be inc, dec or remove") String action) {}
