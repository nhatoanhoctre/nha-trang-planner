package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.ImageResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

@Service
public class PexelsImageProvider implements ImageProvider {
    private final RestClient restClient;
    private final String apiKey;

    public PexelsImageProvider(
            RestClient.Builder builder,
            @Value("${external-api.pexels.base-url:https://api.pexels.com/v1}") String baseUrl,
            @Value("${external-api.pexels.api-key:}") String apiKey) {
        this.apiKey = apiKey;
        this.restClient = builder.baseUrl(baseUrl).build();
    }

    @Override
    @Cacheable(cacheNames = "pexelsImages", key = "#keyword + ':' + #limit")
    public List<ImageResult> searchImages(String keyword, int limit) {
        if (!StringUtils.hasText(apiKey) || !StringUtils.hasText(keyword)) {
            return Collections.emptyList();
        }
        int safeLimit = Math.max(1, Math.min(limit, 8));
        for (int attempt = 1; attempt <= 2; attempt++) {
            try {
                PexelsResponse response = restClient.get()
                        .uri(uri -> uri.path("/search")
                                .queryParam("query", keyword)
                                .queryParam("per_page", safeLimit)
                                .queryParam("orientation", "landscape")
                                .build())
                        .header(HttpHeaders.AUTHORIZATION, apiKey)
                        .retrieve()
                        .body(PexelsResponse.class);
                if (response == null || response.photos() == null) return Collections.emptyList();
                return response.photos().stream().map(photo -> new ImageResult(
                        photo.src().large(),
                        photo.src().medium(),
                        "PEXELS",
                        photo.url(),
                        photo.photographer(),
                        StringUtils.hasText(photo.alt()) ? photo.alt() : keyword
                )).toList();
            } catch (RuntimeException ex) {
                if (attempt == 2) return Collections.emptyList();
            }
        }
        return Collections.emptyList();
    }

    private record PexelsResponse(List<PexelsPhoto> photos) {}
    private record PexelsPhoto(Long id, String url, String photographer, String alt, PexelsSource src) {}
    private record PexelsSource(String medium, String large) {}
}
