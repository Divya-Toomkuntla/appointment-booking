package com.divya.booking.dto;

import java.time.LocalTime;

/** loginEmail is filled only for the admin; patients never see it. */
public record DoctorView(Long id, String name, String specialty, LocalTime startTime,
                         LocalTime endTime, int slotMinutes, boolean active, String loginEmail) {
}
