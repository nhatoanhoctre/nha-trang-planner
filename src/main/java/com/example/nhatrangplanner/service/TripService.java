package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.*;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.ScheduleBlock;
import com.example.nhatrangplanner.entity.SchedulePlaceOption;
import com.example.nhatrangplanner.entity.Trip;
import com.example.nhatrangplanner.entity.TripDay;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.ScheduleBlockRepository;
import com.example.nhatrangplanner.repository.TripDayRepository;
import com.example.nhatrangplanner.repository.TripRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class TripService {
    private final TripRepository tripRepository;
    private final TripDayRepository tripDayRepository;
    private final ScheduleBlockRepository scheduleBlockRepository;
    private final PlaceService placeService;

    public TripService(TripRepository tripRepository,
                       TripDayRepository tripDayRepository,
                       ScheduleBlockRepository scheduleBlockRepository,
                       PlaceService placeService) {
        this.tripRepository = tripRepository;
        this.tripDayRepository = tripDayRepository;
        this.scheduleBlockRepository = scheduleBlockRepository;
        this.placeService = placeService;
    }

    @Cacheable(cacheNames = "tripDetails", key = "#id")
    public TripResponse getById(Long id) {
        return toResponse(tripRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chuyến đi")));
    }

    public TripResponse getBySlug(String slug) {
        return toResponse(tripRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chuyến đi: " + slug)));
    }

    public List<TripDayResponse> getDays(Long tripId) {
        return tripDayRepository.findByTripIdOrderByDayNumberAsc(tripId).stream()
                .map(this::toDay)
                .toList();
    }

    public TripDayResponse getDay(Long tripId, int dayNumber) {
        return toDay(tripDayRepository.findByTripIdAndDayNumber(tripId, dayNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ngày " + dayNumber)));
    }

    public TripDayResponse getDayBySlug(String tripSlug, int dayNumber) {
        Trip trip = tripRepository.findBySlug(tripSlug)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy chuyến đi"));
        return getDay(trip.getId(), dayNumber);
    }

    private TripResponse toResponse(Trip trip) {
        // Always query child rows from the database instead of trusting an in-memory
        // bidirectional collection that may be stale after children are saved separately.
        List<TripDayResponse> days = tripDayRepository.findByTripIdOrderByDayNumberAsc(trip.getId()).stream()
                .map(this::toDay)
                .toList();
        return new TripResponse(trip.getId(), trip.getTitle(), trip.getSlug(), trip.getDescription(),
                trip.getStartDate(), trip.getEndDate(), trip.getArrivalTime(), trip.getDepartureTime(),
                trip.getHeroImageUrl(), days);
    }

    private TripDayResponse toDay(TripDay day) {
        List<ScheduleBlockResponse> blocks = scheduleBlockRepository
                .findByTripDayIdOrderByDisplayOrderAsc(day.getId()).stream()
                .sorted(Comparator.comparing(ScheduleBlock::getDisplayOrder,
                                Comparator.nullsLast(Integer::compareTo))
                        .thenComparing(ScheduleBlock::getStartTime,
                                Comparator.nullsLast(java.time.LocalTime::compareTo)))
                .map(this::toBlock)
                .toList();
        return new TripDayResponse(day.getId(), day.getDayNumber(), day.getTravelDate(), day.getTitle(), day.getSummary(),
                summaryOrNull(day.getHotel()), blocks);
    }

    private ScheduleBlockResponse toBlock(ScheduleBlock block) {
        List<SchedulePlaceOptionResponse> options = block.getPlaceOptions().stream()
                .sorted(Comparator.comparing(SchedulePlaceOption::getOptionOrder,
                        Comparator.nullsLast(Integer::compareTo)))
                .map(option -> new SchedulePlaceOptionResponse(option.getId(), option.getOptionOrder(), option.isRecommended(),
                        option.getSelectionReason(), option.getRecommendedDishes(), option.getEstimatedPricePerPerson(),
                        option.getDistanceFromPreviousPlace(), option.getTravelDuration(), summaryOrNull(option.getPlace())))
                .toList();
        return new ScheduleBlockResponse(block.getId(), block.getBlockType(), block.getTitle(), block.getStartTime(),
                block.getEndTime(), block.getDescription(), summaryOrNull(block.getPrimaryPlace()),
                block.getEstimatedCost(), block.getTravelDistance(), block.getTravelDuration(), block.getNotes(),
                block.getDisplayOrder(), options);
    }

    private PlaceSummaryResponse summaryOrNull(Place place) {
        return place == null ? null : placeService.toSummary(place);
    }
}
