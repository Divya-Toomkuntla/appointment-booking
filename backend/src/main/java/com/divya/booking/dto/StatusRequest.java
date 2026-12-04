package com.divya.booking.dto;

import com.divya.booking.model.AppointmentStatus;
import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Choose a status") AppointmentStatus status) {
}
