package com.divya.booking.service;

import com.divya.booking.dto.AppointmentView;
import com.divya.booking.model.Appointment;
import com.divya.booking.model.AppointmentStatus;
import com.divya.booking.model.Doctor;
import com.divya.booking.model.Role;
import com.divya.booking.model.User;
import com.divya.booking.repository.AppointmentRepository;
import com.divya.booking.repository.DoctorRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Booking and cancelling, with the rules that keep the calendar correct. */
@Service
public class BookingService {

    private final AppointmentRepository appointments;
    private final DoctorRepository doctors;

    public BookingService(AppointmentRepository appointments, DoctorRepository doctors) {
        this.appointments = appointments;
        this.doctors = doctors;
    }

    /** The slots of one doctor on one day. */
    @Transactional(readOnly = true)
    public List<SlotCalculator.Slot> slots(Long doctorId, LocalDate date) {
        Doctor doctor = activeDoctor(doctorId);
        Set<LocalTime> taken = new HashSet<>();
        for (Appointment a : appointments.findByDoctorIdAndDateAndStatus(doctorId, date, AppointmentStatus.BOOKED)) {
            taken.add(a.getTime());
        }
        return SlotCalculator.slotsForDay(doctor.getStartTime(), doctor.getEndTime(),
                doctor.getSlotMinutes(), date, taken, LocalDateTime.now());
    }

    @Transactional
    public AppointmentView book(User patient, Long doctorId, LocalDate date, LocalTime time) {
        Doctor doctor = activeDoctor(doctorId);

        // 1. The time must really be one of this doctor's slots
        if (!SlotCalculator.allSlots(doctor.getStartTime(), doctor.getEndTime(), doctor.getSlotMinutes()).contains(time)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "That time is not one of the doctor's slots.");
        }
        // 2. Not in the past, and not too far ahead
        if (!SlotCalculator.isBookable(date, time, LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "You can book from now up to " + SlotCalculator.MAX_DAYS_AHEAD + " days ahead.");
        }
        // 3. Nobody else has this slot
        String key = Appointment.keyFor(doctorId, date, time);
        if (appointments.existsBySlotKey(key)) {
            throw taken();
        }
        // 4. The patient is not already booked at this time with another doctor
        if (appointments.existsByUserIdAndDateAndTimeAndStatus(patient.getId(), date, time, AppointmentStatus.BOOKED)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You already have an appointment at this time.");
        }

        Appointment a = new Appointment();
        a.setDoctorId(doctor.getId());
        a.setDoctorName(doctor.getName());
        a.setSpecialty(doctor.getSpecialty());
        a.setUserId(patient.getId());
        a.setPatientName(patient.getName());
        a.setDate(date);
        a.setTime(time);
        a.setSlotKey(key);
        try {
            // Two people can pass step 3 at the same moment. The UNIQUE rule on slotKey lets only one save.
            appointments.saveAndFlush(a);
        } catch (DataIntegrityViolationException e) {
            throw taken();
        }
        return view(a, patient);
    }

    @Transactional
    public AppointmentView cancel(User user, Long appointmentId) {
        Appointment a = appointments.findById(appointmentId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found"));
        boolean admin = user.getRole() == Role.ROLE_ADMIN;
        if (!admin && !a.getUserId().equals(user.getId())) {
            // Same message as "not found", so people cannot find out which ids exist
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Appointment not found");
        }
        if (a.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This appointment is already cancelled.");
        }
        if (!LocalDateTime.of(a.getDate(), a.getTime()).isAfter(LocalDateTime.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This appointment has already passed.");
        }
        a.setStatus(AppointmentStatus.CANCELLED);
        a.setSlotKey(null);   // frees the slot for someone else
        appointments.save(a);
        return view(a, user);
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> mine(User user) {
        return appointments.findByUserIdOrderByDateDescTimeDesc(user.getId())
                .stream().map(a -> view(a, user)).toList();
    }

    @Transactional(readOnly = true)
    public List<AppointmentView> all(User admin) {
        return appointments.findAllByOrderByDateDescTimeDesc()
                .stream().map(a -> view(a, admin)).toList();
    }

    private Doctor activeDoctor(Long id) {
        return doctors.findByIdAndActiveTrue(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    private ResponseStatusException taken() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "Sorry, someone just booked this slot. Please pick another.");
    }

    private AppointmentView view(Appointment a, User viewer) {
        boolean future = LocalDateTime.of(a.getDate(), a.getTime()).isAfter(LocalDateTime.now());
        boolean canCancel = a.getStatus() == AppointmentStatus.BOOKED && future;
        return new AppointmentView(a.getId(), a.getDoctorId(), a.getDoctorName(), a.getSpecialty(),
                a.getPatientName(), a.getDate(), a.getTime(), a.getStatus().name(), canCancel);
    }
}
