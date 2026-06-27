package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.TripResponse;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.service.PlaceService;
import com.example.nhatrangplanner.service.TripService;
import com.example.nhatrangplanner.service.SpecialtyDishService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    public static final String DEFAULT_TRIP_SLUG = "nha-trang-3-ngay-2-dem";
    private final TripService tripService;
    private final PlaceService placeService;
    private final SpecialtyDishService specialtyDishService;

    public HomeController(TripService tripService, PlaceService placeService, SpecialtyDishService specialtyDishService) {
        this.tripService = tripService;
        this.placeService = placeService;
        this.specialtyDishService = specialtyDishService;
    }

    @GetMapping("/")
    public String home(Model model) {
        TripResponse trip = tripService.getBySlug(DEFAULT_TRIP_SLUG);
        model.addAttribute("trip", trip);
        model.addAttribute("restaurants", placeService.findByType(PlaceType.RESTAURANT));
        model.addAttribute("hotels", placeService.findByType(PlaceType.HOTEL));
        model.addAttribute("attractions", placeService.findByType(PlaceType.ATTRACTION));
        model.addAttribute("localEateries", placeService.findLocalFoodPlaces("all"));
        model.addAttribute("specialtyDishes", specialtyDishService.findAll(null));
        return "home";
    }
}
