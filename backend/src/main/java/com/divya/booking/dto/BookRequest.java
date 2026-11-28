package com.divya.booking.dto;

import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record BookRequest(
        @NotNull(message = "Choose a doctor") Long doctorId,
        @NotNull(message = "Choose a date") LocalDate date,
        @NotNull(message = "Choose a time") LocalTime time) {
}
