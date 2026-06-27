package com.example.nhatrangplanner.repository;

import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.enums.PlaceType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PlaceRepository extends JpaRepository<Place, Long> {
    Optional<Place> findBySlug(String slug);
    List<Place> findByPlaceTypeOrderByNameAsc(PlaceType placeType);
    Page<Place> findByPlaceType(PlaceType placeType, Pageable pageable);
    boolean existsBySlug(String slug);
    boolean existsBySlugAndIdNot(String slug, Long id);
}
