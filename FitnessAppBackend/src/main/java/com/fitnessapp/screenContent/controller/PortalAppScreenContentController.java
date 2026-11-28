package com.fitnessapp.screenContent.controller;

import com.fitnessapp.screenContent.model.AppScreenContentStatusRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentUpsertRequestDto;
import com.fitnessapp.screenContent.model.AppScreenContentResponseDto;
import com.fitnessapp.screenContent.service.PortalAppScreenContentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static com.fitnessapp.utils.portalUtil.PortalEndpoint.PORTAL_DEV_SCREEN_CONTENT_ENDPOINT;

@RequestMapping(PORTAL_DEV_SCREEN_CONTENT_ENDPOINT)
@RequiredArgsConstructor
@Slf4j
@RestController
public class PortalAppScreenContentController {

    private final PortalAppScreenContentService portalAppScreenContentService;


    @GetMapping
    public ResponseEntity<List<AppScreenContentResponseDto>> getAllScreenContent() {

        log.info("REST request to fetch all screen content");

        return ResponseEntity.ok(
                portalAppScreenContentService.getAllScreenContent()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppScreenContentResponseDto> getScreenContentById(
            @PathVariable Long id
    ) {

        log.info("REST request to fetch screen content with ID: {}", id);

        return ResponseEntity.ok(
                portalAppScreenContentService.getScreenContentById(id)
        );
    }

    @PostMapping
    public ResponseEntity<AppScreenContentResponseDto> createScreenContent(
            @Valid @RequestBody AppScreenContentUpsertRequestDto requestDto
    ) {

        log.info(
                "REST request to create screen content for screenKey: {}",
                requestDto.screenKey()
        );

        AppScreenContentResponseDto response =
                portalAppScreenContentService.createScreenContent(requestDto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<AppScreenContentResponseDto> updateScreenContent(
            @PathVariable Long id,
            @Valid @RequestBody AppScreenContentUpsertRequestDto requestDto
    ) {

        log.info("REST request to update screen content with ID: {}", id);

        return ResponseEntity.ok(
                portalAppScreenContentService.updateScreenContent(id, requestDto)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteScreenContent(
            @PathVariable Long id
    ) {

        log.info("REST request to delete screen content with ID: {}", id);

        portalAppScreenContentService.deleteScreenContent(id);

        return ResponseEntity.noContent().build();
    }


    @PatchMapping("/{id}/status")
    public ResponseEntity<AppScreenContentResponseDto> updateScreenContentStatus(
            @PathVariable Long id,
            @Valid @RequestBody AppScreenContentStatusRequestDto requestDto
    ) {

        log.info(
                "REST request to update screen content status for ID: {}",
                id
        );

        return ResponseEntity.ok(
                portalAppScreenContentService.updateScreenContentStatus(
                        id,
                        requestDto
                )
        );
    }
}