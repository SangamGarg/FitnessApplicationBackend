package com.fitnessapp.screenContent.service;

import com.fitnessapp.screenContent.model.AppScreenContentEntity;
import com.fitnessapp.screenContent.model.AppScreenContentStatusRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentUpsertRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentResponseDto;
import com.fitnessapp.screenContent.repo.AppScreenContentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class PortalAppScreenContentServiceImpl implements PortalAppScreenContentService {

    private final AppScreenContentRepository appScreenContentRepository;


    @Override
    public List<AppScreenContentResponseDto> getAllScreenContent() {

        log.info("Fetching all app screen content");

        List<AppScreenContentResponseDto> response = appScreenContentRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

        log.info("Successfully fetched {} screen content entries", response.size());

        return response;
    }


    @Override
    public AppScreenContentResponseDto getScreenContentById(Long id) {

        log.info("Fetching screen content for ID: {}", id);

        AppScreenContentEntity entity = getEntityById(id);

        return mapToResponse(entity);
    }

    @Override
    @Transactional
    public AppScreenContentResponseDto createScreenContent(
            AppScreenContentUpsertRequestDto requestDto
    ) {

        log.info("Creating screen content for screenKey: {}", requestDto.screenKey());

        String screenKey = normalizeScreenKey(requestDto.screenKey());

        if (appScreenContentRepository.findByScreenKey(screenKey) != null) {
            log.warn("Screen content already exists for screenKey: {}", screenKey);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Screen content already exists for screenKey: " + screenKey
            );
        }

        AppScreenContentEntity entity = AppScreenContentEntity.builder()
                .screenKey(screenKey)
                .title(requestDto.title().trim())
                .subTitle(normalizeOptionalText(requestDto.subTitle()))
                .description(normalizeOptionalText(requestDto.description()))
                .active(requestDto.active() != null ? requestDto.active() : true)
                .build();

        AppScreenContentEntity savedEntity = appScreenContentRepository.save(entity);

        log.info(
                "Successfully created screen content with ID: {} and screenKey: {}",
                savedEntity.getId(),
                savedEntity.getScreenKey()
        );

        return mapToResponse(savedEntity);
    }


    @Override
    @Transactional
    public AppScreenContentResponseDto updateScreenContent(
            Long id,
            AppScreenContentUpsertRequestDto requestDto
    ) {

        log.info("Updating screen content for ID: {}", id);

        AppScreenContentEntity entity = getEntityById(id);

        String screenKey = normalizeScreenKey(requestDto.screenKey());

        AppScreenContentEntity existingScreenContent =
                appScreenContentRepository.findByScreenKey(screenKey);

        if (existingScreenContent != null
                && !existingScreenContent.getId().equals(entity.getId())) {

            log.warn(
                    "Screen key conflict while updating ID: {}. screenKey: {}",
                    id,
                    screenKey
            );

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Screen content already exists for screenKey: " + screenKey
            );
        }

        entity.setScreenKey(screenKey);
        entity.setTitle(requestDto.title().trim());

        if (requestDto.subTitle() != null) {
            entity.setSubTitle(normalizeOptionalText(requestDto.subTitle()));
        }

        if (requestDto.description() != null) {
            entity.setDescription(normalizeOptionalText(requestDto.description()));
        }

        if (requestDto.active() != null) {
            entity.setActive(requestDto.active());
        }

        AppScreenContentEntity updatedEntity = appScreenContentRepository.save(entity);

        log.info(
                "Successfully updated screen content for ID: {} and screenKey: {}",
                updatedEntity.getId(),
                updatedEntity.getScreenKey()
        );

        return mapToResponse(updatedEntity);
    }

    @Override
    @Transactional
    public void deleteScreenContent(Long id) {

        log.info("Deleting screen content for ID: {}", id);

        AppScreenContentEntity entity = getEntityById(id);

        appScreenContentRepository.delete(entity);

        log.info(
                "Successfully deleted screen content with ID: {} and screenKey: {}",
                id,
                entity.getScreenKey()
        );
    }


    @Override
    @Transactional
    public AppScreenContentResponseDto updateScreenContentStatus(
            Long id,
            AppScreenContentStatusRequestDto requestDto
    ) {

        log.info(
                "Updating screen content status for ID: {} to active: {}",
                id,
                requestDto.active()
        );

        AppScreenContentEntity entity = getEntityById(id);

        entity.setActive(requestDto.active());

        AppScreenContentEntity updatedEntity = appScreenContentRepository.save(entity);

        log.info(
                "Successfully updated screen content status for ID: {}",
                id
        );

        return mapToResponse(updatedEntity);
    }

    private AppScreenContentEntity getEntityById(Long id) {

        return appScreenContentRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Screen content not found for ID: {}", id);

                    return new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Screen content not found with ID: " + id
                    );
                });
    }

    private AppScreenContentResponseDto mapToResponse(
            AppScreenContentEntity entity
    ) {

        return new AppScreenContentResponseDto(
                entity.getId(),
                entity.getScreenKey(),
                entity.getTitle(),
                entity.getSubTitle(),
                entity.getDescription(),
                entity.isActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }


    private String normalizeScreenKey(String screenKey) {

        if (screenKey == null || screenKey.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Screen key cannot be blank"
            );
        }

        return screenKey.trim().toUpperCase();
    }

    private String normalizeOptionalText(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }
}