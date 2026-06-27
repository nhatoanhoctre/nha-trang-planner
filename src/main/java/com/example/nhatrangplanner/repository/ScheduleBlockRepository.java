package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.ScheduleBlock;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScheduleBlockRepository extends JpaRepository<ScheduleBlock, Long> {
    @EntityGraph(attributePaths = {"tripDay"})
    List<ScheduleBlock> findAll();

    List<ScheduleBlock> findByTripDayIdOrderByDisplayOrderAsc(Long tripDayId);
}
