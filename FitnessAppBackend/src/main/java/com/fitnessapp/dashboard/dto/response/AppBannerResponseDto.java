package com.fitnessapp.dashboard.dto.response;

import com.fitnessapp.dashboard.dto.BannerActionType;

import java.time.Instant;

public record AppBannerResponseDto(
        Long id,
        String bannerKey,
        String title,
        String subTitle,
        String description,
        String imageUrl,
        String mobileImageUrl,
        String actionLabel,
        BannerActionType actionType,
        String actionValue,
        Integer displayOrder,
        boolean dismissible,
        boolean active,
        Instant startAt,
        Instant endAt,
        boolean trackingEnabled) {
}