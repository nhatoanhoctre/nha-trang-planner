package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.ApiResponse;
import com.example.nhatrangplanner.dto.TripDayResponse;
import com.example.nhatrangplanner.dto.TripResponse;
import com.example.nhatrangplanner.service.TripService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trips")
public class TripApiController {
    private final TripService tripService;

    public TripApiController(TripService tripService) {
        this.tripService = tripService;
    }

    @GetMapping("/{id}")
    public ApiResponse<TripResponse> getTrip(@PathVariable Long id) {
        return ApiResponse.ok("Lấy dữ liệu thành công", tripService.getById(id));
    }

    @GetMapping("/{id}/days")
    public ApiResponse<List<TripDayResponse>> getDays(@PathVariable Long id) {
        return ApiResponse.ok("Lấy danh sách ngày thành công", tripService.getDays(id));
    }

    @GetMapping("/{id}/days/{dayNumber}")
    public ApiResponse<TripDayResponse> getDay(@PathVariable Long id, @PathVariable int dayNumber) {
        return ApiResponse.ok("Lấy lịch trình ngày thành công", tripService.getDay(id, dayNumber));
    }
}
