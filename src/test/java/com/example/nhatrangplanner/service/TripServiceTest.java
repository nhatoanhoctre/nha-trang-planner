package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.PlaceSummaryResponse;
import com.example.nhatrangplanner.dto.TripDayResponse;
import com.example.nhatrangplanner.entity.*;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.enums.ScheduleBlockType;
import com.example.nhatrangplanner.repository.ScheduleBlockRepository;
import com.example.nhatrangplanner.repository.TripDayRepository;
import com.example.nhatrangplanner.repository.TripRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TripServiceTest {
    @Mock TripRepository tripRepository;
    @Mock TripDayRepository tripDayRepository;
    @Mock ScheduleBlockRepository scheduleBlockRepository;
    @Mock PlaceService placeService;
    private TripService tripService;

    @BeforeEach
    void setUp() {
        tripService = new TripService(tripRepository, tripDayRepository, scheduleBlockRepository, placeService);
    }

    @Test
    void sortsScheduleBlocksAndRestaurantOptions() {
        TripDay day = new TripDay();
        day.setId(1L);
        day.setDayNumber(1);
        day.setTravelDate(LocalDate.of(2026, 6, 29));
        day.setTitle("Ngày 1");

        ScheduleBlock late = block(2L, 2, LocalTime.of(18, 30));
        ScheduleBlock early = block(1L, 1, LocalTime.of(14, 0));
        Place p1 = place(1L, "Quán 1");
        Place p2 = place(2L, "Quán 2");
        SchedulePlaceOption option2 = option(2L, 2, p2);
        SchedulePlaceOption option1 = option(1L, 1, p1);
        late.setPlaceOptions(List.of(option2, option1));
        day.setScheduleBlocks(List.of(late, early));

        when(tripDayRepository.findByTripIdAndDayNumber(1L, 1)).thenReturn(Optional.of(day));
        when(scheduleBlockRepository.findByTripDayIdOrderByDisplayOrderAsc(1L))
                .thenReturn(List.of(late, early));
        when(placeService.toSummary(any(Place.class))).thenAnswer(invocation -> {
            Place p = invocation.getArgument(0);
            return new PlaceSummaryResponse(p.getId(), p.getName(), p.getSlug(), p.getPlaceType(), p.getAddress(),
                    null, null, null, null, null, null, null, null, List.of(), null);
        });

        TripDayResponse response = tripService.getDay(1L, 1);

        assertEquals(1L, response.scheduleBlocks().get(0).id());
        assertEquals(1L, response.scheduleBlocks().get(1).placeOptions().get(0).id());
        assertEquals(2L, response.scheduleBlocks().get(1).placeOptions().get(1).id());
    }

    private ScheduleBlock block(Long id, int order, LocalTime time) {
        ScheduleBlock b = new ScheduleBlock();
        b.setId(id);
        b.setDisplayOrder(order);
        b.setStartTime(time);
        b.setEndTime(time.plusHours(1));
        b.setTitle("Block " + id);
        b.setBlockType(ScheduleBlockType.ACTIVITY);
        return b;
    }

    private Place place(Long id, String name) {
        Place p = new Place();
        p.setId(id); p.setName(name); p.setSlug("quan-" + id); p.setPlaceType(PlaceType.RESTAURANT); p.setAddress("Nha Trang");
        return p;
    }

    private SchedulePlaceOption option(Long id, int order, Place place) {
        SchedulePlaceOption o = new SchedulePlaceOption();
        o.setId(id); o.setOptionOrder(order); o.setPlace(place); return o;
    }
}
