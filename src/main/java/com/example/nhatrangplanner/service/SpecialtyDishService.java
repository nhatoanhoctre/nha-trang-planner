package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.SpecialtyDishResponse;
import com.example.nhatrangplanner.entity.SpecialtyDish;
import com.example.nhatrangplanner.enums.DishCategory;
import com.example.nhatrangplanner.repository.SpecialtyDishRepository;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SpecialtyDishService {
    private final SpecialtyDishRepository specialtyDishRepository;
    private final PlaceService placeService;

    public SpecialtyDishService(SpecialtyDishRepository specialtyDishRepository, PlaceService placeService) {
        this.specialtyDishRepository = specialtyDishRepository;
        this.placeService = placeService;
    }

    @Cacheable(cacheNames = "specialtyDishes", key = "#category == null ? 'all' : #category.name()")
    public List<SpecialtyDishResponse> findAll(DishCategory category) {
        List<SpecialtyDish> dishes = category == null
                ? specialtyDishRepository.findAllByOrderByDisplayOrderAscNameAsc()
                : specialtyDishRepository.findByCategoryOrderByDisplayOrderAscNameAsc(category);
        return dishes.stream().map(this::toResponse).toList();
    }

    private SpecialtyDishResponse toResponse(SpecialtyDish dish) {
        return new SpecialtyDishResponse(
                dish.getId(), dish.getSlug(), dish.getName(), dish.getCategory(),
                dish.getCategory().getDisplayName(), dish.getShortDescription(), dish.getHowToEnjoy(),
                dish.getTypicalPrice(), dish.getPriceUnit(), dish.getImageUrl(), dish.getImageAlt(),
                placeService.toSummary(dish.getRecommendedPlace()));
    }
}
