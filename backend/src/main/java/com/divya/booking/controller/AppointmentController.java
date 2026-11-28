package com.divya.booking.controller;

import com.divya.booking.dto.AppointmentView;
import com.divya.booking.dto.BookRequest;
import com.divya.booking.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 *   POST /api/appointments               book a slot
 *   GET  /api/appointments/mine          my appointments
 *   POST /api/appointments/{id}/cancel   cancel one of mine
 */
@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final BookingService booking;
    private final CurrentUser currentUser;

    public AppointmentController(BookingService booking, CurrentUser currentUser) {
        this.booking = booking;
        this.currentUser = currentUser;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AppointmentView book(@Valid @RequestBody BookRequest request, Authentication authentication) {
        return booking.book(currentUser.of(authentication), request.doctorId(), request.date(), request.time());
    }

    @GetMapping("/mine")
    public List<AppointmentView> mine(Authentication authentication) {
        return booking.mine(currentUser.of(authentication));
    }

    @PostMapping("/{id}/cancel")
    public AppointmentView cancel(@PathVariable Long id, Authentication authentication) {
        return booking.cancel(currentUser.of(authentication), id);
    }
}
