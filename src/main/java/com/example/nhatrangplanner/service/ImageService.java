package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.ImageResult;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.PlaceImage;
import com.example.nhatrangplanner.repository.PlaceImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class ImageService {
    private final PlaceService placeService;
    private final PlaceImageRepository imageRepository;
    private final ImageProvider imageProvider;

    public ImageService(PlaceService placeService, PlaceImageRepository imageRepository, ImageProvider imageProvider) {
        this.placeService = placeService;
        this.imageRepository = imageRepository;
        this.imageProvider = imageProvider;
    }

    @Transactional
    public List<ImageResult> getOrLoadPlaceImages(Long placeId) {
        List<PlaceImage> stored = imageRepository.findByPlaceIdOrderByDisplayOrderAsc(placeId);
        if (!stored.isEmpty()) return stored.stream().map(placeService::toImage).toList();

        Place place = placeService.getEntity(placeId);
        String keyword = StringUtils.hasText(place.getImageKeyword()) ? place.getImageKeyword() : place.getName() + " Nha Trang";
        List<ImageResult> remote = imageProvider.searchImages(keyword, 6);
        int order = 1;
        for (ImageResult result : remote) {
            PlaceImage image = new PlaceImage();
            image.setPlace(place);
            image.setImageUrl(result.imageUrl());
            image.setThumbnailUrl(result.thumbnailUrl());
            image.setSource(result.source());
            image.setSourcePageUrl(result.sourcePageUrl());
            image.setPhotographerName(result.photographerName());
            image.setAltText(result.altText());
            image.setDisplayOrder(order++);
            image.setCover(order == 2);
            if (image.isCover()) place.setCoverImageUrl(result.imageUrl());
            imageRepository.save(image);
        }
        if (!remote.isEmpty()) return remote;
        return List.of(new ImageResult(PlaceService.FALLBACK_IMAGE, PlaceService.FALLBACK_IMAGE,
                "LOCAL", null, null, "Ảnh dự phòng " + place.getName()));
    }

    public List<ImageResult> search(String keyword, int limit) {
        List<ImageResult> results = imageProvider.searchImages(keyword, limit);
        if (!results.isEmpty()) return results;
        return List.of(new ImageResult(PlaceService.FALLBACK_IMAGE, PlaceService.FALLBACK_IMAGE,
                "LOCAL", null, null, "Không tìm thấy ảnh phù hợp"));
    }
}
