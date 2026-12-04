package com.divya.booking.controller;

import com.divya.booking.dto.AppointmentView;
import com.divya.booking.dto.DoctorLoginRequest;
import com.divya.booking.dto.DoctorRequest;
import com.divya.booking.dto.DoctorView;
import com.divya.booking.dto.StatsView;
import com.divya.booking.model.AppointmentStatus;
import com.divya.booking.model.Doctor;
import com.divya.booking.model.Role;
import com.divya.booking.model.User;
import com.divya.booking.repository.AppointmentRepository;
import com.divya.booking.repository.DoctorRepository;
import com.divya.booking.repository.UserRepository;
import com.divya.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

/**
 * Admin only (see SecurityConfig: /api/admin/** needs ROLE_ADMIN).
 *
 *   GET  /api/admin/doctors                    all doctors, including hidden ones
 *   POST /api/admin/doctors                    add a doctor
 *   PUT  /api/admin/doctors/{id}               change name, specialty, hours, slot length
 *   POST /api/admin/doctors/{id}/toggle        hide or show a doctor
 *   POST /api/admin/doctors/{id}/login         create the doctor's own login (email + password)
 *   GET  /api/admin/appointments               every booking
 *   POST /api/admin/appointments/{id}/cancel   cancel any booking
 *   GET  /api/admin/stats                      today / booked / completed / no-show / cancelled
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final DoctorRepository doctors;
    private final UserRepository users;
    private final AppointmentRepository appointments;
    private final BookingService booking;
    private final CurrentUser currentUser;
    private final PasswordEncoder passwordEncoder;

    public AdminController(DoctorRepository doctors, UserRepository users, AppointmentRepository appointments,
                           BookingService booking, CurrentUser currentUser, PasswordEncoder passwordEncoder) {
        this.doctors = doctors;
        this.users = users;
        this.appointments = appointments;
        this.booking = booking;
        this.currentUser = currentUser;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/doctors")
    public List<DoctorView> allDoctors() {
        return doctors.findAllByOrderByNameAsc().stream().map(this::view).toList();
    }

    @PostMapping("/doctors")
    @ResponseStatus(HttpStatus.CREATED)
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

    /** Creates a login with ROLE_DOCTOR and links it to this doctor. */
    @PostMapping("/doctors/{id}/login")
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorView createLogin(@PathVariable Long id, @Valid @RequestBody DoctorLoginRequest request) {
        Doctor d = find(id);
        if (d.getUserId() != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This doctor already has a login.");
        }
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmail(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered.");
        }
        User user = new User();
        user.setName(d.getName());
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.ROLE_DOCTOR);
        users.save(user);
        d.setUserId(user.getId());
        return view(doctors.save(d));
    }

    @GetMapping("/appointments")
    public List<AppointmentView> appointments() {
        return booking.all();
    }

    @PostMapping("/appointments/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, Authentication authentication) {
        return booking.cancel(currentUser.of(authentication), id);
    }

    @GetMapping("/stats")
    public StatsView stats() {
        return new StatsView(
                appointments.countByDateAndStatusNot(LocalDate.now(), AppointmentStatus.CANCELLED),
                appointments.countByStatus(AppointmentStatus.BOOKED),
                appointments.countByStatus(AppointmentStatus.COMPLETED),
                appointments.countByStatus(AppointmentStatus.NO_SHOW),
                appointments.countByStatus(AppointmentStatus.CANCELLED));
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
        String loginEmail = d.getUserId() == null ? null
                : users.findById(d.getUserId()).map(User::getEmail).orElse(null);
        return new DoctorView(d.getId(), d.getName(), d.getSpecialty(), d.getStartTime(),
                d.getEndTime(), d.getSlotMinutes(), d.isActive(), loginEmail);
    }
}
