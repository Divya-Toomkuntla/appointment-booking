package com.divya.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * canCancel: still booked and in the future.
 * canMark:   still booked and the visit time has started (the doctor can set Completed or No-show).
 */
public record AppointmentView(Long id, Long doctorId, String doctorName, String specialty,
                              String patientName, LocalDate date, LocalTime time,
                              String status, boolean canCancel, boolean canMark) {
}
