package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.service.TripService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class TripController {
    private final TripService tripService;

    public TripController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping("/chuyen-di/{slug}")
    public String trip(@PathVariable String slug, Model model) {
        model.addAttribute("trip", tripService.getBySlug(slug));
        return "trip-detail";
    }

    @GetMapping("/chuyen-di/{slug}/ngay/{dayNumber}")
    public String tripDay(@PathVariable String slug, @PathVariable int dayNumber, Model model) {
        model.addAttribute("trip", tripService.getBySlug(slug));
        model.addAttribute("selectedDay", tripService.getDayBySlug(slug, dayNumber));
        return "trip-detail";
    }
}
