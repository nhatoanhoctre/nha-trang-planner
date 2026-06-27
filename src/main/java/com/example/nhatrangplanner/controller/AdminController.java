package com.example.nhatrangplanner.controller;

import com.example.nhatrangplanner.dto.PlaceImageForm;
import com.example.nhatrangplanner.dto.ScheduleOptionForm;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.ScheduleBlock;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.service.PlaceImageAdminService;
import com.example.nhatrangplanner.service.PlaceService;
import com.example.nhatrangplanner.service.ScheduleOptionAdminService;
import com.example.nhatrangplanner.service.ScheduleService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {
    private final PlaceService placeService;
    private final ScheduleService scheduleService;
    private final PlaceImageAdminService imageAdminService;
    private final ScheduleOptionAdminService optionAdminService;

    public AdminController(PlaceService placeService, ScheduleService scheduleService,
                           PlaceImageAdminService imageAdminService, ScheduleOptionAdminService optionAdminService) {
        this.placeService = placeService;
        this.scheduleService = scheduleService;
        this.imageAdminService = imageAdminService;
        this.optionAdminService = optionAdminService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("places", placeService.findAllEntities());
        model.addAttribute("scheduleBlocks", scheduleService.findAll());
        return "admin/dashboard";
    }

    @GetMapping("/places/new")
    public String createForm(Model model) {
        model.addAttribute("place", new Place());
        model.addAttribute("types", PlaceType.values());
        model.addAttribute("formTitle", "Thêm địa điểm");
        return "admin/place-form";
    }

    @PostMapping("/places")
    public String create(@Valid @ModelAttribute Place place, BindingResult bindingResult,
                         Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("types", PlaceType.values());
            model.addAttribute("formTitle", "Thêm địa điểm");
            return "admin/place-form";
        }
        try {
            placeService.save(place);
            redirectAttributes.addFlashAttribute("success", "Đã thêm địa điểm");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("slug", "duplicate", ex.getMessage());
            model.addAttribute("types", PlaceType.values());
            model.addAttribute("formTitle", "Thêm địa điểm");
            return "admin/place-form";
        }
    }

    @GetMapping("/places/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("place", placeService.getEntity(id));
        model.addAttribute("types", PlaceType.values());
        model.addAttribute("formTitle", "Sửa địa điểm");
        return "admin/place-form";
    }

    @PostMapping("/places/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute Place place,
                         BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            place.setId(id);
            model.addAttribute("types", PlaceType.values());
            model.addAttribute("formTitle", "Sửa địa điểm");
            return "admin/place-form";
        }
        try {
            placeService.update(id, place);
            redirectAttributes.addFlashAttribute("success", "Đã cập nhật địa điểm");
            return "redirect:/admin";
        } catch (IllegalArgumentException ex) {
            bindingResult.rejectValue("slug", "duplicate", ex.getMessage());
            place.setId(id);
            model.addAttribute("types", PlaceType.values());
            model.addAttribute("formTitle", "Sửa địa điểm");
            return "admin/place-form";
        }
    }

    @PostMapping("/places/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        placeService.delete(id);
        redirectAttributes.addFlashAttribute("success", "Đã xóa địa điểm");
        return "redirect:/admin";
    }

    @GetMapping("/places/{id}/images")
    public String imageManager(@PathVariable Long id, Model model) {
        model.addAttribute("place", placeService.getEntity(id));
        model.addAttribute("images", imageAdminService.list(id));
        model.addAttribute("imageForm", new PlaceImageForm());
        return "admin/place-images";
    }

    @PostMapping("/places/{id}/images")
    public String addImage(@PathVariable Long id, @Valid @ModelAttribute("imageForm") PlaceImageForm form,
                           BindingResult bindingResult, Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("place", placeService.getEntity(id));
            model.addAttribute("images", imageAdminService.list(id));
            return "admin/place-images";
        }
        imageAdminService.add(id, form);
        redirectAttributes.addFlashAttribute("success", "Đã thêm hình ảnh");
        return "redirect:/admin/places/" + id + "/images";
    }

    @PostMapping("/places/{placeId}/images/{imageId}/move")
    public String moveImage(@PathVariable Long placeId, @PathVariable Long imageId, @RequestParam int direction) {
        imageAdminService.move(placeId, imageId, direction);
        return "redirect:/admin/places/" + placeId + "/images";
    }

    @PostMapping("/places/{placeId}/images/{imageId}/cover")
    public String coverImage(@PathVariable Long placeId, @PathVariable Long imageId) {
        imageAdminService.setCover(placeId, imageId);
        return "redirect:/admin/places/" + placeId + "/images";
    }

    @PostMapping("/places/{placeId}/images/{imageId}/delete")
    public String deleteImage(@PathVariable Long placeId, @PathVariable Long imageId) {
        imageAdminService.delete(placeId, imageId);
        return "redirect:/admin/places/" + placeId + "/images";
    }

    @GetMapping("/schedule/{id}/options")
    public String optionManager(@PathVariable Long id, Model model) {
        model.addAttribute("block", scheduleService.get(id));
        model.addAttribute("options", optionAdminService.list(id));
        model.addAttribute("places", placeService.findAllEntities());
        model.addAttribute("optionForm", new ScheduleOptionForm());
        return "admin/schedule-options";
    }

    @PostMapping("/schedule/{id}/options")
    public String addOption(@PathVariable Long id, @Valid @ModelAttribute("optionForm") ScheduleOptionForm form,
                            BindingResult bindingResult, Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("block", scheduleService.get(id));
            model.addAttribute("options", optionAdminService.list(id));
            model.addAttribute("places", placeService.findAllEntities());
            return "admin/schedule-options";
        }
        optionAdminService.add(id, form);
        return "redirect:/admin/schedule/" + id + "/options";
    }

    @PostMapping("/schedule/{blockId}/options/{optionId}")
    public String updateOption(@PathVariable Long blockId, @PathVariable Long optionId,
                               @Valid @ModelAttribute ScheduleOptionForm form, BindingResult bindingResult,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", "Dữ liệu lựa chọn chưa hợp lệ");
            return "redirect:/admin/schedule/" + blockId + "/options";
        }
        optionAdminService.update(blockId, optionId, form);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật lựa chọn");
        return "redirect:/admin/schedule/" + blockId + "/options";
    }

    @PostMapping("/schedule/{blockId}/options/{optionId}/delete")
    public String deleteOption(@PathVariable Long blockId, @PathVariable Long optionId) {
        optionAdminService.delete(blockId, optionId);
        return "redirect:/admin/schedule/" + blockId + "/options";
    }

    @GetMapping("/schedule/{id}/edit")
    public String scheduleForm(@PathVariable Long id, Model model) {
        model.addAttribute("block", scheduleService.get(id));
        return "admin/schedule-form";
    }

    @PostMapping("/schedule/{id}")
    public String updateSchedule(@PathVariable Long id, @ModelAttribute("block") ScheduleBlock block,
                                 RedirectAttributes redirectAttributes) {
        scheduleService.update(id, block);
        redirectAttributes.addFlashAttribute("success", "Đã cập nhật lịch trình");
        return "redirect:/admin";
    }
}
