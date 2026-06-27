package com.example.nhatrangplanner.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class PlaceImageForm {
    @NotBlank(message = "URL ảnh không được để trống")
    @Pattern(regexp = "https?://.*", message = "URL ảnh phải bắt đầu bằng http:// hoặc https://")
    private String imageUrl;

    private String thumbnailUrl;
    private String altText;
    private String photographerName;
    private String sourcePageUrl;
}
