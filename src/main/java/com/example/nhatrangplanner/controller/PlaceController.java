package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.service.PlaceService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

@Controller
public class PlaceController {
    private final PlaceService placeService;

    public PlaceController(PlaceService placeService) {
        this.placeService = placeService;
    }

    @GetMapping("/dia-diem")
    public String places(@RequestParam(required = false) PlaceType type,
                         @RequestParam(required = false) BigDecimal maxPrice,
                         @RequestParam(required = false) BigDecimal minRating,
                         @RequestParam(required = false) String tag,
                         @RequestParam(defaultValue = "name") String sort,
                         @RequestParam(defaultValue = "0") int page,
                         Model model) {
        model.addAttribute("placePage", placeService.findPage(type, maxPrice, minRating, tag, sort, page, 12));
        model.addAttribute("selectedType", type);
        model.addAttribute("maxPrice", maxPrice);
        model.addAttribute("minRating", minRating);
        model.addAttribute("tag", tag);
        model.addAttribute("sort", sort);
        model.addAttribute("types", PlaceType.values());
        model.addAttribute("pageTitle", "Khám phá địa điểm Nha Trang");
        return "place-list";
    }

    @GetMapping("/am-thuc")
    public String restaurants(Model model) {
        model.addAttribute("places", placeService.findByTypes(List.of(PlaceType.RESTAURANT, PlaceType.LOCAL_EATERY)));
        model.addAttribute("pageTitle", "Ẩm thực Nha Trang: hải sản & quán local");
        return "place-grid";
    }

    @GetMapping("/khach-san")
    public String hotels(Model model) {
        model.addAttribute("places", placeService.findByType(PlaceType.HOTEL));
        model.addAttribute("pageTitle", "Khách sạn trong lịch trình");
        return "place-grid";
    }

    @GetMapping("/dia-diem/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        model.addAttribute("place", placeService.getBySlug(slug));
        return "place-detail";
    }
}
