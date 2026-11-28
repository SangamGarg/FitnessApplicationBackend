package com.fitnessapp.screenContent.service;

import com.fitnessapp.screenContent.model.AppScreenContentClientResponseDto;

public interface AppScreenContentService {
    AppScreenContentClientResponseDto getScreenContent(String screenKey);
}
