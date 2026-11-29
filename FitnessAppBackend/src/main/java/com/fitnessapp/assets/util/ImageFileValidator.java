package com.fitnessapp.assets.util;

import com.fitnessapp.assets.config.AssetStorageProperties;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil.ImageFormat;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil.ImageValidationPolicy;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil.ValidatedImage;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;

@Component
@RequiredArgsConstructor
public class ImageFileValidator {

    private final AssetStorageProperties properties;

    public ValidatedImage validate(MultipartFile file) {

        ImageValidationPolicy policy =
                new ImageValidationPolicy(
                        properties.getMaxFileSize().toBytes(),
                        Set.of(
                                ImageFormat.JPEG,
                                ImageFormat.PNG,
                                ImageFormat.WEBP,
                                ImageFormat.GIF
                        ),
                        true,
                        true
                );

        return AppImageAssetValidatorUtil.validate(
                file,
                policy
        );
    }

    public boolean isSupportedImage(byte[] data) {

        return AppImageAssetValidatorUtil.detectFormat(data) != null;
    }
}