package com.divya.booking.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalTime;

public record DoctorRequest(
        @NotBlank(message = "Name is required") @Size(max = 100, message = "Name is too long") String name,
        @NotBlank(message = "Specialty is required") @Size(max = 100, message = "Specialty is too long") String specialty,
        @NotNull(message = "Start time is required") LocalTime startTime,
        @NotNull(message = "End time is required") LocalTime endTime,
        @Min(value = 10, message = "A slot must be 10 to 120 minutes")
        @Max(value = 120, message = "A slot must be 10 to 120 minutes") int slotMinutes) {
}
