package com.divya.booking.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentView(Long id, Long doctorId, String doctorName, String specialty,
                              String patientName, LocalDate date, LocalTime time,
                              String status, boolean canCancel) {
}
