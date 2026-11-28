package com.fitnessapp.screenContent.service;


import com.fitnessapp.screenContent.model.AppScreenContentClientResponseDto;
import com.fitnessapp.screenContent.model.AppScreenContentEntity;
import com.fitnessapp.screenContent.repo.AppScreenContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AppScreenContentServiceImpl implements AppScreenContentService {
    private final AppScreenContentRepository appScreenContentRepository;

    @Override
    @Transactional(readOnly = true)
    public AppScreenContentClientResponseDto getScreenContent(String screenKey) {
        AppScreenContentEntity entity = appScreenContentRepository.findByScreenKeyAndActiveTrue(screenKey);

        return new AppScreenContentClientResponseDto(
                entity != null ? entity.getScreenKey() : null,
                entity != null ? entity.getTitle() : null,
                entity != null ? entity.getSubTitle() : null,
                entity != null ? entity.getDescription() : null
        );
    }
}

