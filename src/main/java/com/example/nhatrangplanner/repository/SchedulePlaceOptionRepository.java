package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.SchedulePlaceOption;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SchedulePlaceOptionRepository extends JpaRepository<SchedulePlaceOption, Long> {
    @EntityGraph(attributePaths = {"place"})
    List<SchedulePlaceOption> findByScheduleBlockIdOrderByOptionOrderAsc(Long scheduleBlockId);
}
