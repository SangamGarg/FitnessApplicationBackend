package com.fitnessapp.screenContent.service;

import com.fitnessapp.screenContent.model.AppScreenContentStatusRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentUpsertRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentResponseDto;

import java.util.List;

public interface PortalAppScreenContentService {

    List<AppScreenContentResponseDto> getAllScreenContent();

    AppScreenContentResponseDto getScreenContentById(Long id);

    AppScreenContentResponseDto createScreenContent(
            AppScreenContentUpsertRequestDto requestDto
    );

    AppScreenContentResponseDto updateScreenContent(
            Long id,
            AppScreenContentUpsertRequestDto requestDto
    );

    void deleteScreenContent(Long id);

    AppScreenContentResponseDto updateScreenContentStatus(
            Long id,
            AppScreenContentStatusRequestDto requestDto
    );
}