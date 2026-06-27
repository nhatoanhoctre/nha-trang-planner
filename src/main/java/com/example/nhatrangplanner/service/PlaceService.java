package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.ImageResult;
import com.example.nhatrangplanner.dto.PlaceDetailResponse;
import com.example.nhatrangplanner.dto.PlaceSummaryResponse;
import com.example.nhatrangplanner.entity.Place;
import com.example.nhatrangplanner.entity.PlaceImage;
import com.example.nhatrangplanner.entity.PlaceTag;
import com.example.nhatrangplanner.enums.PlaceType;
import com.example.nhatrangplanner.exception.ResourceNotFoundException;
import com.example.nhatrangplanner.repository.PlaceRepository;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PlaceService {
    public static final String FALLBACK_IMAGE = "/images/placeholders/place-default.svg";
    private final PlaceRepository placeRepository;

    public PlaceService(PlaceRepository placeRepository) {
        this.placeRepository = placeRepository;
    }

    @Cacheable(cacheNames = "placeDetails", key = "#id")
    public PlaceDetailResponse getById(Long id) {
        return toDetail(getEntity(id));
    }

    public PlaceDetailResponse getBySlug(String slug) {
        return toDetail(placeRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa điểm: " + slug)));
    }

    public Place getEntity(Long id) {
        return placeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy địa điểm có mã " + id));
    }

    public List<PlaceSummaryResponse> findByType(PlaceType type) {
        return placeRepository.findByPlaceTypeOrderByNameAsc(type).stream().map(this::toSummary).toList();
    }

    public List<PlaceSummaryResponse> findByTypes(List<PlaceType> types) {
        if (types == null || types.isEmpty()) return List.of();
        return types.stream()
                .flatMap(type -> placeRepository.findByPlaceTypeOrderByNameAsc(type).stream())
                .map(this::toSummary)
                .sorted(Comparator.comparing(PlaceSummaryResponse::name, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public List<PlaceSummaryResponse> findLocalFoodPlaces(String filter) {
        return findByTypes(List.of(PlaceType.LOCAL_EATERY, PlaceType.SPECIALTY_SHOP)).stream()
                .filter(place -> switch (filter == null ? "all" : filter) {
                    case "cakes" -> hasTag(place, "Món bánh");
                    case "snacks" -> hasTag(place, "Ăn xế") || hasTag(place, "Ăn vặt");
                    case "thap-ba" -> hasTag(place, "Gần Tháp Bà");
                    case "under-100" -> place.averagePrice() != null && place.averagePrice().compareTo(new BigDecimal("100000")) <= 0;
                    default -> true;
                })
                .toList();
    }

    private boolean hasTag(PlaceSummaryResponse place, String tag) {
        return place.tags() != null && place.tags().stream().anyMatch(value -> value.equalsIgnoreCase(tag));
    }

    public Page<PlaceSummaryResponse> findPage(PlaceType type, BigDecimal maxPrice, BigDecimal minRating,
                                                    String tag, String sort, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 50);
        List<PlaceSummaryResponse> filtered = (type == null
                ? placeRepository.findAll().stream()
                : placeRepository.findByPlaceTypeOrderByNameAsc(type).stream())
                .map(this::toSummary)
                .filter(place -> maxPrice == null || place.averagePrice() == null || place.averagePrice().compareTo(maxPrice) <= 0)
                .filter(place -> minRating == null || (place.preferredRating() != null && place.preferredRating().compareTo(minRating) >= 0))
                .filter(place -> !StringUtils.hasText(tag) || place.tags().stream().anyMatch(value -> value.toLowerCase().contains(tag.toLowerCase())))
                .sorted(placeComparator(sort))
                .toList();
        int from = Math.min(safePage * safeSize, filtered.size());
        int to = Math.min(from + safeSize, filtered.size());
        return new PageImpl<>(filtered.subList(from, to), PageRequest.of(safePage, safeSize), filtered.size());
    }

    private Comparator<PlaceSummaryResponse> placeComparator(String sort) {
        if ("price-asc".equals(sort)) {
            return Comparator.comparing(PlaceSummaryResponse::averagePrice, Comparator.nullsLast(Comparator.naturalOrder()));
        }
        if ("rating-desc".equals(sort)) {
            return Comparator.comparing(PlaceSummaryResponse::preferredRating, Comparator.nullsLast(Comparator.reverseOrder()));
        }
        return Comparator.comparing(PlaceSummaryResponse::name, String.CASE_INSENSITIVE_ORDER);
    }

    public List<Place> findAllEntities() {
        return placeRepository.findAll().stream().sorted(Comparator.comparing(Place::getName)).toList();
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public Place save(Place place) {
        boolean duplicate = place.getId() == null
                ? placeRepository.existsBySlug(place.getSlug())
                : placeRepository.existsBySlugAndIdNot(place.getSlug(), place.getId());
        if (duplicate) throw new IllegalArgumentException("Slug đã tồn tại: " + place.getSlug());
        normalizeOptionalUrls(place);
        return placeRepository.save(place);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public Place update(Long id, Place form) {
        Place current = getEntity(id);
        if (placeRepository.existsBySlugAndIdNot(form.getSlug(), id)) {
            throw new IllegalArgumentException("Slug đã tồn tại: " + form.getSlug());
        }
        current.setName(form.getName());
        current.setSlug(form.getSlug());
        current.setPlaceType(form.getPlaceType());
        current.setAddress(form.getAddress());
        current.setLatitude(form.getLatitude());
        current.setLongitude(form.getLongitude());
        current.setShortDescription(form.getShortDescription());
        current.setFullDescription(form.getFullDescription());
        current.setHighlights(form.getHighlights());
        current.setOpeningHours(form.getOpeningHours());
        current.setPhone(form.getPhone());
        current.setWebsiteUrl(form.getWebsiteUrl());
        current.setMapUrl(form.getMapUrl());
        current.setAveragePrice(form.getAveragePrice());
        current.setPriceUnit(form.getPriceUnit());
        current.setGoogleRating(form.getGoogleRating());
        current.setTripadvisorRating(form.getTripadvisorRating());
        current.setFoodyRating(form.getFoodyRating());
        current.setReviewCount(form.getReviewCount());
        current.setImageKeyword(form.getImageKeyword());
        current.setCoverImageUrl(form.getCoverImageUrl());
        normalizeOptionalUrls(current);
        return placeRepository.save(current);
    }

    @Transactional
    @CacheEvict(cacheNames = {"placeDetails", "tripDetails", "specialtyDishes"}, allEntries = true)
    public void delete(Long id) {
        if (!placeRepository.existsById(id)) throw new ResourceNotFoundException("Không tìm thấy địa điểm");
        placeRepository.deleteById(id);
    }

    private void normalizeOptionalUrls(Place place) {
        if (!StringUtils.hasText(place.getWebsiteUrl())) place.setWebsiteUrl(null);
        if (!StringUtils.hasText(place.getMapUrl()) && place.getLatitude() != null && place.getLongitude() != null) {
            place.setMapUrl("https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude());
        }
        if (!StringUtils.hasText(place.getCoverImageUrl())) place.setCoverImageUrl(FALLBACK_IMAGE);
    }

    public PlaceSummaryResponse toSummary(Place place) {
        if (place == null) return null;
        return new PlaceSummaryResponse(
                place.getId(), place.getName(), place.getSlug(), place.getPlaceType(), place.getAddress(),
                place.getLatitude(), place.getLongitude(), place.getShortDescription(), place.getAveragePrice(), place.getPriceUnit(), preferredRating(place),
                place.getReviewCount(), cover(place), place.getTags().stream().map(PlaceTag::getTagName).toList(), mapUrl(place));
    }

    public PlaceDetailResponse toDetail(Place place) {
        List<ImageResult> images = place.getImages().stream().map(this::toImage).toList();
        if (images.isEmpty()) {
            images = List.of(new ImageResult(cover(place), cover(place), "LOCAL", null, null,
                    "Ảnh minh họa " + place.getName()));
        }
        return new PlaceDetailResponse(
                place.getId(), place.getName(), place.getSlug(), place.getPlaceType(), place.getAddress(),
                place.getLatitude(), place.getLongitude(), place.getShortDescription(), place.getFullDescription(),
                place.getHighlights(), place.getOpeningHours(), place.getPhone(), place.getWebsiteUrl(), mapUrl(place),
                place.getAveragePrice(), place.getPriceUnit(), place.getGoogleRating(), place.getTripadvisorRating(),
                place.getFoodyRating(), place.getReviewCount(), cover(place), images,
                place.getTags().stream().map(PlaceTag::getTagName).toList());
    }

    public ImageResult toImage(PlaceImage image) {
        return new ImageResult(image.getImageUrl(), image.getThumbnailUrl(), image.getSource(),
                image.getSourcePageUrl(), image.getPhotographerName(), image.getAltText());
    }

    private BigDecimal preferredRating(Place place) {
        if (place.getGoogleRating() != null) return place.getGoogleRating();
        if (place.getTripadvisorRating() != null) return place.getTripadvisorRating();
        return place.getFoodyRating();
    }

    private String cover(Place place) {
        if (StringUtils.hasText(place.getCoverImageUrl())) return place.getCoverImageUrl();
        return place.getImages().stream().filter(PlaceImage::isCover).findFirst()
                .or(() -> place.getImages().stream().findFirst())
                .map(PlaceImage::getImageUrl).orElse(FALLBACK_IMAGE);
    }

    private String mapUrl(Place place) {
        if (StringUtils.hasText(place.getMapUrl())) return place.getMapUrl();
        if (place.getLatitude() != null && place.getLongitude() != null) {
            return "https://www.google.com/maps/search/?api=1&query=" + place.getLatitude() + "," + place.getLongitude();
        }
        return "https://www.google.com/maps/search/?api=1&query=" + place.getName().replace(" ", "+") + "+Nha+Trang";
    }
}
