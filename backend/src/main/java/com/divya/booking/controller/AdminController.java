package com.divya.booking.controller;

import com.divya.booking.dto.AppointmentView;
import com.divya.booking.dto.DoctorRequest;
import com.divya.booking.dto.DoctorView;
import com.divya.booking.model.Doctor;
import com.divya.booking.repository.DoctorRepository;
import com.divya.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

/**
 * Admin only (see SecurityConfig: /api/admin/** needs ROLE_ADMIN).
 *
 *   GET  /api/admin/doctors              all doctors, including hidden ones
 *   POST /api/admin/doctors              add a doctor
 *   PUT  /api/admin/doctors/{id}         change name, specialty, hours, slot length
 *   POST /api/admin/doctors/{id}/toggle  hide or show a doctor
 *   GET  /api/admin/appointments         every booking
 *   POST /api/admin/appointments/{id}/cancel   cancel any booking
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DoctorRepository doctors;
    private final BookingService booking;
    private final CurrentUser currentUser;

    public AdminController(DoctorRepository doctors, BookingService booking, CurrentUser currentUser) {
        this.doctors = doctors;
        this.booking = booking;
        this.currentUser = currentUser;
    }

    @GetMapping("/doctors")
    public List<DoctorView> allDoctors() {
        return doctors.findAllByOrderByNameAsc().stream().map(this::view).toList();
    }

    @PostMapping("/doctors")
    @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.CREATED)
    public DoctorView add(@Valid @RequestBody DoctorRequest request) {
        Doctor d = new Doctor();
        apply(d, request);
        return view(doctors.save(d));
    }

    @PutMapping("/doctors/{id}")
    public DoctorView update(@PathVariable Long id, @Valid @RequestBody DoctorRequest request) {
        Doctor d = find(id);
        apply(d, request);
        return view(doctors.save(d));
    }

    @PostMapping("/doctors/{id}/toggle")
    public DoctorView toggle(@PathVariable Long id) {
        Doctor d = find(id);
        d.setActive(!d.isActive());
        return view(doctors.save(d));
    }

    @GetMapping("/appointments")
    public List<AppointmentView> appointments(Authentication authentication) {
        return booking.all(currentUser.of(authentication));
    }

    @PostMapping("/appointments/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, Authentication authentication) {
        return booking.cancel(currentUser.of(authentication), id);
    }

    private void apply(Doctor d, DoctorRequest r) {
        if (!r.endTime().isAfter(r.startTime())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End time must be after start time");
        }
        d.setName(r.name().trim());
        d.setSpecialty(r.specialty().trim());
        d.setStartTime(r.startTime());
        d.setEndTime(r.endTime());
        d.setSlotMinutes(r.slotMinutes());
    }

    private Doctor find(Long id) {
        return doctors.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Doctor not found"));
    }

    private DoctorView view(Doctor d) {
        return new DoctorView(d.getId(), d.getName(), d.getSpecialty(), d.getStartTime(),
                d.getEndTime(), d.getSlotMinutes(), d.isActive());
    }
}
