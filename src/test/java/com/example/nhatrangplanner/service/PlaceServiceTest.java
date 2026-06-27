package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.PlaceDetailResponse;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.PlaceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlaceServiceTest {
    @Mock
    private PlaceRepository placeRepository;
    private PlaceService placeService;

    @BeforeEach
    void setUp() {
        placeService = new PlaceService(placeRepository);
    }

    @Test
    void usesFallbackImageWhenPlaceHasNoImages() {
        Place place = new Place();
        place.setId(1L);
        place.setName("Hòn Tằm");
        place.setSlug("hon-tam");
        place.setPlaceType(PlaceType.ISLAND);
        place.setAddress("Nha Trang");
        when(placeRepository.findById(1L)).thenReturn(Optional.of(place));

        PlaceDetailResponse response = placeService.getById(1L);

        assertEquals(PlaceService.FALLBACK_IMAGE, response.coverImageUrl());
        assertEquals(1, response.images().size());
        assertEquals(PlaceService.FALLBACK_IMAGE, response.images().get(0).imageUrl());
    }

    @Test
    void throwsNotFoundForMissingPlace() {
        when(placeRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> placeService.getById(99L));
    }
}
