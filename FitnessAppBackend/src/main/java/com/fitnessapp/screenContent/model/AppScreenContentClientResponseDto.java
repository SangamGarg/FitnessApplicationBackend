package com.fitnessapp.screenContent.model;


public record AppScreenContentClientResponseDto(
        String screenKey,
        String title,
        String subTitle,
        String description
) {
}