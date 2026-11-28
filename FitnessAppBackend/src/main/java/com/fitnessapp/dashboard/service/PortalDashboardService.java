package com.fitnessapp.dashboard.service;

import com.fitnessapp.dashboard.dto.request.BannerReorderRequestDto;
import com.fitnessapp.dashboard.dto.request.BannerStatusRequestDto;
import com.fitnessapp.dashboard.dto.request.BannerUpsertRequestDto;
import com.fitnessapp.dashboard.dto.response.AppBannerResponseDto;
import com.fitnessapp.dashboard.dto.response.DashboardResponseDto;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface PortalDashboardService {

    List<AppBannerResponseDto> getAllBanners();

    AppBannerResponseDto getBannerById(Long id);

    AppBannerResponseDto createBanner(
            BannerUpsertRequestDto requestDto, MultipartFile image, MultipartFile mobileImage
    );

    AppBannerResponseDto updateBanner(
            Long id,
            BannerUpsertRequestDto requestDto, MultipartFile image, MultipartFile mobileImage
    );

    void deleteBanner(Long id);

    AppBannerResponseDto updateBannerStatus(
            Long id,
            BannerStatusRequestDto requestDto
    );

    void reorderBanners(BannerReorderRequestDto requestDto);
}
