package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.TripDay;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TripDayRepository extends JpaRepository<TripDay, Long> {
    Optional<TripDay> findByTripIdAndDayNumber(Long tripId, Integer dayNumber);
    List<TripDay> findByTripIdOrderByDayNumberAsc(Long tripId);
}
