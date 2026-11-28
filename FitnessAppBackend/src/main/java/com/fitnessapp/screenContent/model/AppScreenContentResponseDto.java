package com.fitnessapp.screenContent.model;

import java.time.Instant;

public record AppScreenContentResponseDto(

        Long id,
        String screenKey,
        String title,
        String subTitle,
        String description,
        boolean active,
        Instant createdAt,
        Instant updatedAt

) {
}