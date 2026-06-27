package com.example.nhatrangplanner.dto;

public record ImageResult(
        String imageUrl,
        String thumbnailUrl,
        String source,
        String sourcePageUrl,
        String photographerName,
        String altText
) {}
