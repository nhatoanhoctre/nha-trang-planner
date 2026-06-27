package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.enums.DishCategory;
import com.example.nhatrangplanner.service.PlaceService;
import com.example.nhatrangplanner.service.SpecialtyDishService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class LocalFoodController {
    private final PlaceService placeService;
    private final SpecialtyDishService specialtyDishService;

    public LocalFoodController(PlaceService placeService, SpecialtyDishService specialtyDishService) {
        this.placeService = placeService;
        this.specialtyDishService = specialtyDishService;
    }

    @GetMapping("/am-thuc-dia-phuong")
    public String localFood(@RequestParam(defaultValue = "all") String filter,
                            @RequestParam(required = false) DishCategory category,
                            Model model) {
        model.addAttribute("localPlaces", placeService.findLocalFoodPlaces(filter));
        model.addAttribute("specialtyDishes", specialtyDishService.findAll(category));
        model.addAttribute("dishCategories", DishCategory.values());
        model.addAttribute("selectedFilter", filter);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("pageTitle", "Quán local & món đặc sản Nha Trang");
        return "local-food";
    }
}
