package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.ScheduleOptionForm;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.ScheduleBlock;
import com.example.nhatrangplanner.entity.SchedulePlaceOption;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.SchedulePlaceOptionRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ScheduleOptionAdminService {
    private final SchedulePlaceOptionRepository repository;
    private final ScheduleService scheduleService;
    private final PlaceService placeService;

    public ScheduleOptionAdminService(SchedulePlaceOptionRepository repository, ScheduleService scheduleService, PlaceService placeService) {
        this.repository = repository;
        this.scheduleService = scheduleService;
        this.placeService = placeService;
    }

    public List<SchedulePlaceOption> list(Long blockId) {
        scheduleService.get(blockId);
        return repository.findByScheduleBlockIdOrderByOptionOrderAsc(blockId);
    }

    @Transactional
    @CacheEvict(cacheNames = "tripDetails", allEntries = true)
    public SchedulePlaceOption add(Long blockId, ScheduleOptionForm form) {
        ScheduleBlock block = scheduleService.get(blockId);
        Place place = placeService.getEntity(form.getPlaceId());
        SchedulePlaceOption option = new SchedulePlaceOption();
        option.setScheduleBlock(block);
        option.setPlace(place);
        apply(option, form);
        return repository.save(option);
    }

    @Transactional
    @CacheEvict(cacheNames = "tripDetails", allEntries = true)
    public SchedulePlaceOption update(Long blockId, Long optionId, ScheduleOptionForm form) {
        SchedulePlaceOption option = repository.findById(optionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lựa chọn"));
        if (!option.getScheduleBlock().getId().equals(blockId)) throw new ResourceNotFoundException("Lựa chọn không thuộc mốc lịch trình");
        option.setPlace(placeService.getEntity(form.getPlaceId()));
        apply(option, form);
        return repository.save(option);
    }

    @Transactional
    @CacheEvict(cacheNames = "tripDetails", allEntries = true)
    public void delete(Long blockId, Long optionId) {
        SchedulePlaceOption option = repository.findById(optionId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lựa chọn"));
        if (!option.getScheduleBlock().getId().equals(blockId)) throw new ResourceNotFoundException("Lựa chọn không thuộc mốc lịch trình");
        repository.delete(option);
    }

    private void apply(SchedulePlaceOption option, ScheduleOptionForm form) {
        option.setOptionOrder(form.getOptionOrder());
        option.setSelectionReason(form.getSelectionReason());
        option.setRecommendedDishes(form.getRecommendedDishes());
        option.setEstimatedPricePerPerson(form.getEstimatedPricePerPerson());
        option.setDistanceFromPreviousPlace(form.getDistanceFromPreviousPlace());
        option.setTravelDuration(form.getTravelDuration());
        option.setRecommended(form.isRecommended());
    }
}
