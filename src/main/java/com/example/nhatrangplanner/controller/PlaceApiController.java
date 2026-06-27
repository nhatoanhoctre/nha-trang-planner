package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.ApiResponse;
import com.example.nhatrangplanner.dto.ImageResult;
import com.example.nhatrangplanner.dto.PlaceDetailResponse;
import com.example.nhatrangplanner.dto.PlaceSummaryResponse;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.service.ImageService;
import com.example.nhatrangplanner.service.PlaceService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/places")
public class PlaceApiController {
    private final PlaceService placeService;
    private final ImageService imageService;

    public PlaceApiController(PlaceService placeService, ImageService imageService) {
        this.placeService = placeService;
        this.imageService = imageService;
    }

    @GetMapping("/{id}")
    public ApiResponse<PlaceDetailResponse> getPlace(@PathVariable Long id) {
        return ApiResponse.ok("Lấy dữ liệu thành công", placeService.getById(id));
    }

    @GetMapping("/{id}/images")
    public ApiResponse<List<ImageResult>> getImages(@PathVariable Long id) {
        return ApiResponse.ok("Lấy hình ảnh thành công", imageService.getOrLoadPlaceImages(id));
    }

    @GetMapping
    public ApiResponse<List<PlaceSummaryResponse>> byType(@RequestParam(defaultValue = "RESTAURANT") PlaceType type) {
        return ApiResponse.ok("Lấy danh sách địa điểm thành công", placeService.findByType(type));
    }
}
