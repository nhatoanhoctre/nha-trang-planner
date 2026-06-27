package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.PlaceImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PlaceImageRepository extends JpaRepository<PlaceImage, Long> {
    List<PlaceImage> findByPlaceIdOrderByDisplayOrderAsc(Long placeId);
    long countByPlaceId(Long placeId);
}
