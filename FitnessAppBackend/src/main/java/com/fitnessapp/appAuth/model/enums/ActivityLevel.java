package com.fitnessapp.appAuth.model.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ActivityLevel {

    LEVEL_1(
            "Sedentary",
            "Little or no exercise",
            1.200
    ),

    LEVEL_2(
            "Lightly Active",
            "Light exercise 1-3 days per week",
            1.375
    ),

    LEVEL_3(
            "Moderately Active",
            "Moderate exercise 3-5 days per week",
            1.550
    ),

    LEVEL_4(
            "Very Active",
            "Hard exercise 6-7 days per week",
            1.725
    ),

    LEVEL_5(
            "Extremely Active",
            "Intense training or physically demanding job",
            1.900
    );

    private final String displayName;
    private final String description;
    private final double multiplier;
}