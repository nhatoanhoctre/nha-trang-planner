package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.entity.ScheduleBlock;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.ScheduleBlockRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleService {
    private final ScheduleBlockRepository repository;

    public ScheduleService(ScheduleBlockRepository repository) {
        this.repository = repository;
    }

    public List<ScheduleBlock> findAll() {
        return repository.findAll();
    }

    public ScheduleBlock get(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy mốc lịch trình"));
    }

    @Transactional
    @CacheEvict(cacheNames = "tripDetails", allEntries = true)
    public ScheduleBlock update(Long id, ScheduleBlock form) {
        ScheduleBlock block = get(id);
        if (form.getEndTime().isBefore(form.getStartTime())) {
            throw new IllegalArgumentException("Thời gian kết thúc không được trước thời gian bắt đầu");
        }
        block.setTitle(form.getTitle());
        block.setStartTime(form.getStartTime());
        block.setEndTime(form.getEndTime());
        block.setDescription(form.getDescription());
        block.setEstimatedCost(form.getEstimatedCost());
        block.setTravelDistance(form.getTravelDistance());
        block.setTravelDuration(form.getTravelDuration());
        block.setNotes(form.getNotes());
        block.setDisplayOrder(form.getDisplayOrder());
        return repository.save(block);
    }
}
