package com.divya.booking.dto;

import java.time.LocalTime;

public record DoctorView(Long id, String name, String specialty, LocalTime startTime,
                         LocalTime endTime, int slotMinutes, boolean active) {
}
