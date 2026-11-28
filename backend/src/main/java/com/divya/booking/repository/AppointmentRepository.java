package com.divya.booking.repository;

import com.divya.booking.model.Appointment;
import com.divya.booking.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

    /** Times already taken for one doctor on one day (cancelled ones do not count). */
    List<Appointment> findByDoctorIdAndDateAndStatus(Long doctorId, LocalDate date, AppointmentStatus status);

    boolean existsBySlotKey(String slotKey);

    /** Stops one patient from holding two doctors at the same time. */
    boolean existsByUserIdAndDateAndTimeAndStatus(Long userId, LocalDate date, LocalTime time, AppointmentStatus status);

    List<Appointment> findByUserIdOrderByDateDescTimeDesc(Long userId);

    List<Appointment> findAllByOrderByDateDescTimeDesc();
}
