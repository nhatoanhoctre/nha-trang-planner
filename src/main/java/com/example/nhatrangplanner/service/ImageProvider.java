package com.example.nhatrangplanner.service;

import com.example.nhatrangplanner.dto.ImageResult;

import java.util.List;

public interface ImageProvider {
    List<ImageResult> searchImages(String keyword, int limit);
}
