package com.divya.booking.config;

import com.divya.booking.model.Doctor;
import com.divya.booking.repository.DoctorRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

/** Adds four sample doctors the first time the app starts, so the site is not empty. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final DoctorRepository doctors;

    public DataInitializer(DoctorRepository doctors) {
        this.doctors = doctors;
    }

    @Override
    public void run(String... args) {
        if (doctors.count() > 0) {
            return;
        }
        doctors.saveAll(List.of(
                doctor("Dr. Anitha Rao", "General Physician", 9, 13, 30),
                doctor("Dr. Rahul Verma", "Dentist", 10, 16, 30),
                doctor("Dr. Sneha Reddy", "Dermatologist", 14, 18, 20),
                doctor("Dr. Karthik Iyer", "Orthopedic", 9, 12, 30)));
    }

    private Doctor doctor(String name, String specialty, int fromHour, int toHour, int slotMinutes) {
        Doctor d = new Doctor();
        d.setName(name);
        d.setSpecialty(specialty);
        d.setStartTime(LocalTime.of(fromHour, 0));
        d.setEndTime(LocalTime.of(toHour, 0));
        d.setSlotMinutes(slotMinutes);
        return d;
    }
}
