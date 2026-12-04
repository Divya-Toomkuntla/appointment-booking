package com.divya.booking.controller;

import com.divya.booking.dto.DoctorView;
import com.divya.booking.repository.DoctorRepository;
import com.divya.booking.service.BookingService;
import com.divya.booking.service.SlotCalculator;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

/**
 *   GET /api/doctors                        doctors patients can book
 *   GET /api/doctors/{id}/slots?date=YYYY-MM-DD   the day's slots, each free or taken
 */
@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorRepository doctors;
    private final BookingService booking;

    public DoctorController(DoctorRepository doctors, BookingService booking) {
        this.doctors = doctors;
        this.booking = booking;
    }

    @GetMapping
    public List<DoctorView> list() {
        return doctors.findByActiveTrueOrderByNameAsc().stream()
                .map(d -> new DoctorView(d.getId(), d.getName(), d.getSpecialty(), d.getStartTime(),
                        d.getEndTime(), d.getSlotMinutes(), d.isActive(), null))
                .toList();
    }

    @GetMapping("/{id}/slots")
    public List<SlotCalculator.Slot> slots(@PathVariable Long id,
                                           @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return booking.slots(id, date);
    }
}
