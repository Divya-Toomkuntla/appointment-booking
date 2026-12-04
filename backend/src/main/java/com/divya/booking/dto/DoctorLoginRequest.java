package com.divya.booking.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DoctorLoginRequest(
        @NotBlank(message = "Email is required") @Email(message = "Enter a valid email") String email,
        @NotBlank(message = "Password is required")
        @Size(min = 6, max = 100, message = "Password must be 6 to 100 characters") String password) {
}
