package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TripRepository extends JpaRepository<Trip, Long> {
    Optional<Trip> findBySlug(String slug);
}
