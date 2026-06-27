package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.ApiResponse;
import com.example.nhatrangplanner.dto.SpecialtyDishResponse;
import com.example.nhatrangplanner.enums.DishCategory;
import com.example.nhatrangplanner.service.SpecialtyDishService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/specialty-dishes")
public class SpecialtyDishApiController {
    private final SpecialtyDishService specialtyDishService;

    public SpecialtyDishApiController(SpecialtyDishService specialtyDishService) {
        this.specialtyDishService = specialtyDishService;
    }

    @GetMapping
    public ApiResponse<List<SpecialtyDishResponse>> list(@RequestParam(required = false) DishCategory category) {
        return ApiResponse.ok("Lấy danh sách đặc sản thành công", specialtyDishService.findAll(category));
    }
}
