package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.ApiResponse;
import com.example.nhatrangplanner.dto.ImageResult;
import com.example.nhatrangplanner.service.ImageService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequestMapping("/api/images")
public class ImageController {
    private final ImageService imageService;

    public ImageController(ImageService imageService) {
        this.imageService = imageService;
    }

    @GetMapping("/search")
    public ApiResponse<List<ImageResult>> search(
            @RequestParam @NotBlank String keyword,
            @RequestParam(defaultValue = "6") @Min(1) @Max(8) int limit) {
        return ApiResponse.ok("Tìm ảnh thành công", imageService.search(keyword, limit));
    }
}
