package com.divya.booking.repository;

import com.divya.booking.model.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    List<Doctor> findByActiveTrueOrderByNameAsc();
    List<Doctor> findAllByOrderByNameAsc();
    Optional<Doctor> findByIdAndActiveTrue(Long id);
    Optional<Doctor> findByUserId(Long userId);
}
