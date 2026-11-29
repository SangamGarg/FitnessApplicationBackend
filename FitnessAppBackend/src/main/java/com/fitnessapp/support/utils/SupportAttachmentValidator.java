package com.fitnessapp.support.utils;

import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil.MultiImageValidationPolicy;
import com.fitnessapp.utils.appUtil.AppImageAssetValidatorUtil.ValidatedImage;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Component
public class SupportAttachmentValidator {

    private static final MultiImageValidationPolicy POLICY =
            new MultiImageValidationPolicy(
                    3,
                    10L * 1024 * 1024,
                    AppImageAssetValidatorUtil.STANDARD_IMAGE_POLICY
            );

    public List<ValidatedImage> validate(
            List<MultipartFile> files
    ) {

        return AppImageAssetValidatorUtil.validateAll(
                files,
                POLICY
        );
    }
}