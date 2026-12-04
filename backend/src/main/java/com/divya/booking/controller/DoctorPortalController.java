package com.divya.booking.controller;

import com.divya.booking.dto.AppointmentView;
import com.divya.booking.dto.StatusRequest;
import com.divya.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * For logged-in doctors only (see SecurityConfig: /api/doctor/** needs ROLE_DOCTOR).
 *
 *   GET  /api/doctor/appointments                 my own appointments
 *   POST /api/doctor/appointments/{id}/status     body {"status":"COMPLETED"} or {"status":"NO_SHOW"}
 *   POST /api/doctor/appointments/{id}/cancel     cancel one of my visits
 */
@RestController
@RequestMapping("/api/doctor")
public class DoctorPortalController {

    private final BookingService booking;
    private final CurrentUser currentUser;

    public DoctorPortalController(BookingService booking, CurrentUser currentUser) {
        this.booking = booking;
        this.currentUser = currentUser;
    }

    @GetMapping("/appointments")
    public List<AppointmentView> schedule(Authentication authentication) {
        return booking.schedule(currentUser.of(authentication));
    }

    @PostMapping("/appointments/{id}/status")
    public AppointmentView mark(@PathVariable Long id, @Valid @RequestBody StatusRequest request,
                                Authentication authentication) {
        return booking.mark(currentUser.of(authentication), id, request.status());
    }

    @PostMapping("/appointments/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, Authentication authentication) {
        return booking.cancel(currentUser.of(authentication), id);
    }
}
