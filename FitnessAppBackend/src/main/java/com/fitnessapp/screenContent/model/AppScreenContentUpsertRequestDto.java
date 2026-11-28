package com.fitnessapp.screenContent.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record AppScreenContentUpsertRequestDto(

        @NotBlank(message = "Screen key is required")
        @Size(max = 100, message = "Screen key must not exceed 100 characters")
        String screenKey,

        @NotBlank(message = "Title is required")
        @Size(max = 150, message = "Title must not exceed 150 characters")
        String title,

        @Size(max = 250, message = "Subtitle must not exceed 250 characters")
        String subTitle,

        @Size(max = 1000, message = "Description must not exceed 1000 characters")
        String description,

        Boolean active
) {
}