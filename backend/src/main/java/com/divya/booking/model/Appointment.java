package com.divya.booking.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * One booking.
 *
 * NO DOUBLE BOOKING: slotKey looks like "3|2026-12-01|10:30" while the appointment is BOOKED,
 * and is set to null when it is cancelled. The database has a UNIQUE rule on slotKey, so even if
 * two people press "Book" at the same moment, the database accepts only one of them.
 * (A unique column allows many nulls, so cancelled bookings never block a slot.)
 */
@Entity
@Table(name = "appointments",
        uniqueConstraints = @UniqueConstraint(name = "uk_slot", columnNames = "slotKey"))
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long doctorId;

    @Column(nullable = false, length = 100)
    private String doctorName;

    @Column(nullable = false, length = 100)
    private String specialty;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String patientName;

    @Column(name = "appt_date", nullable = false)
    private LocalDate date;

    @Column(name = "appt_time", nullable = false)
    private LocalTime time;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)   // plain text column, so new values never need a table change
    @Column(nullable = false, length = 20)
    private AppointmentStatus status = AppointmentStatus.BOOKED;

    @Column(length = 60)
    private String slotKey;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public static String keyFor(Long doctorId, LocalDate date, LocalTime time) {
        return doctorId + "|" + date + "|" + time;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDoctorId() { return doctorId; }
    public void setDoctorId(Long doctorId) { this.doctorId = doctorId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public AppointmentStatus getStatus() { return status; }
    public void setStatus(AppointmentStatus status) { this.status = status; }
    public String getSlotKey() { return slotKey; }
    public void setSlotKey(String slotKey) { this.slotKey = slotKey; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
