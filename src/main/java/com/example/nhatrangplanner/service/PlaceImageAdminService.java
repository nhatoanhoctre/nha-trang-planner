package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.PlaceImageForm;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.PlaceImage;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.PlaceImageRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Collections;
import java.util.List;

@Service
public class PlaceImageAdminService {
    private final PlaceImageRepository repository;
    private final PlaceService placeService;

    public PlaceImageAdminService(PlaceImageRepository repository, PlaceService placeService) {
        this.repository = repository;
        this.placeService = placeService;
    }

    public List<PlaceImage> list(Long placeId) {
        placeService.getEntity(placeId);
        return repository.findByPlaceIdOrderByDisplayOrderAsc(placeId);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public PlaceImage add(Long placeId, PlaceImageForm form) {
        Place place = placeService.getEntity(placeId);
        PlaceImage image = new PlaceImage();
        image.setPlace(place);
        image.setImageUrl(form.getImageUrl());
        image.setThumbnailUrl(StringUtils.hasText(form.getThumbnailUrl()) ? form.getThumbnailUrl() : form.getImageUrl());
        image.setAltText(StringUtils.hasText(form.getAltText()) ? form.getAltText() : "Hình ảnh " + place.getName());
        image.setPhotographerName(form.getPhotographerName());
        image.setSourcePageUrl(form.getSourcePageUrl());
        image.setSource("MANUAL");
        long existingCount = repository.countByPlaceId(placeId);
        image.setDisplayOrder((int) existingCount + 1);
        image.setCover(existingCount == 0);
        if (existingCount == 0) place.setCoverImageUrl(form.getImageUrl());
        return repository.save(image);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public void move(Long placeId, Long imageId, int direction) {
        List<PlaceImage> images = repository.findByPlaceIdOrderByDisplayOrderAsc(placeId);
        int index = -1;
        for (int i = 0; i < images.size(); i++) {
            if (images.get(i).getId().equals(imageId)) { index = i; break; }
        }
        if (index < 0) throw new ResourceNotFoundException("Không tìm thấy hình ảnh");
        int target = index + direction;
        if (target < 0 || target >= images.size()) return;
        Collections.swap(images, index, target);
        for (int i = 0; i < images.size(); i++) images.get(i).setDisplayOrder(i + 1);
        repository.saveAll(images);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public void setCover(Long placeId, Long imageId) {
        List<PlaceImage> images = repository.findByPlaceIdOrderByDisplayOrderAsc(placeId);
        boolean found = false;
        for (PlaceImage image : images) {
            boolean cover = image.getId().equals(imageId);
            image.setCover(cover);
            if (cover) image.getPlace().setCoverImageUrl(image.getImageUrl());
            found |= cover;
        }
        if (!found) throw new ResourceNotFoundException("Không tìm thấy hình ảnh");
        repository.saveAll(images);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public void delete(Long placeId, Long imageId) {
        PlaceImage image = repository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy hình ảnh"));
        if (!image.getPlace().getId().equals(placeId)) throw new ResourceNotFoundException("Hình ảnh không thuộc địa điểm");
        Place place = image.getPlace();
        boolean deletedCover = image.isCover();
        repository.delete(image);
        List<PlaceImage> remaining = repository.findByPlaceIdOrderByDisplayOrderAsc(placeId);
        for (int i = 0; i < remaining.size(); i++) {
            PlaceImage current = remaining.get(i);
            current.setDisplayOrder(i + 1);
            if (deletedCover && i == 0) {
                current.setCover(true);
                current.getPlace().setCoverImageUrl(current.getImageUrl());
            }
        }
        if (deletedCover && remaining.isEmpty()) place.setCoverImageUrl(PlaceService.FALLBACK_IMAGE);
        repository.saveAll(remaining);
    }
}
