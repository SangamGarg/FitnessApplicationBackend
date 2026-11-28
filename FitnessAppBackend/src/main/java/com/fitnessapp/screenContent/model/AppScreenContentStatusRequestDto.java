package com.fitnessapp.screenContent.model;

import jakarta.validation.constraints.NotNull;

public record AppScreenContentStatusRequestDto(

        @NotNull(message = "Active status is required")
        Boolean active

) {
}