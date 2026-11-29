
package com.fitnessapp.utils.appUtil;

import org.springframework.http.HttpStatus;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class AppImageAssetValidatorUtil {

    private AppImageAssetValidatorUtil() {
    }

    private static final Set<String> JPEG_MIME_TYPES =
            Set.of("image/jpeg", "image/jpg");

    private static final Set<String> PNG_MIME_TYPES =
            Set.of("image/png");

    private static final Set<String> WEBP_MIME_TYPES =
            Set.of("image/webp");

    private static final Set<String> GIF_MIME_TYPES =
            Set.of("image/gif");

    /**
     * Standard image policy for most application uploads.
     * JPEG, PNG, and WEBP.
     */
    public static final ImageValidationPolicy STANDARD_IMAGE_POLICY =
            new ImageValidationPolicy(
                    5L * 1024 * 1024,
                    Set.of(ImageFormat.JPEG, ImageFormat.PNG, ImageFormat.WEBP),
                    true,
                    true
            );

    /**
     * Image policy for support attachments.
     * Each attachment is limited to 5 MB.
     */
    public static final ImageValidationPolicy SUPPORT_IMAGE_POLICY =
            STANDARD_IMAGE_POLICY;

    /**
     * Image policy for assets that support GIF files.
     */
    public static final ImageValidationPolicy GIF_IMAGE_POLICY =
            new ImageValidationPolicy(
                    5L * 1024 * 1024,
                    Set.of(
                            ImageFormat.JPEG,
                            ImageFormat.PNG,
                            ImageFormat.WEBP,
                            ImageFormat.GIF
                    ),
                    true,
                    true
            );

    /**
     * Validates a single image using the supplied policy.
     *
     * @param file   uploaded image
     * @param policy validation policy
     * @return validated image metadata
     */
    public static ValidatedImage validate(
            MultipartFile file,
            ImageValidationPolicy policy
    ) {

        if (file == null || file.isEmpty()) {
            throw badRequest("Image file cannot be empty.");
        }

        if (policy == null) {
            throw new IllegalArgumentException(
                    "Image validation policy cannot be null."
            );
        }

        if (policy.maxFileSizeBytes() <= 0) {
            throw new IllegalArgumentException(
                    "Maximum image size must be greater than zero."
            );
        }

        if (file.getSize() > policy.maxFileSizeBytes()) {
            throw payloadTooLarge(
                    "Image exceeds the maximum allowed size."
            );
        }

        byte[] bytes;

        try (InputStream inputStream = file.getInputStream()) {

            // Read no more than the allowed size + one byte.
            // This also guards against streams whose size is unknown
            // or inconsistent with the MultipartFile metadata.
            bytes = inputStream.readNBytes(
                    Math.toIntExact(
                            Math.min(
                                    policy.maxFileSizeBytes() + 1,
                                    Integer.MAX_VALUE
                            )
                    )
            );

        } catch (IOException exception) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Unable to read uploaded image.",
                    exception
            );
        }

        if (bytes.length == 0) {
            throw badRequest("Image file cannot be empty.");
        }

        if (bytes.length > policy.maxFileSizeBytes()) {
            throw payloadTooLarge(
                    "Image exceeds the maximum allowed size."
            );
        }

        ImageFormat detectedFormat = detectFormat(bytes);

        if (detectedFormat == null) {
            throw unsupportedMediaType(
                    "Unsupported image file content."
            );
        }

        if (!policy.allowedFormats().contains(detectedFormat)) {
            throw unsupportedMediaType(
                    "This image format is not allowed."
            );
        }

        if (policy.validateContentType()) {
            validateContentType(file, detectedFormat);
        }

        if (policy.validateExtension()) {
            validateExtension(file, detectedFormat);
        }

        return new ValidatedImage(
                detectedFormat.contentType(),
                detectedFormat.extension(),
                bytes.length,
                detectedFormat,
                bytes
        );
    }

    /**
     * Validates multiple images, including maximum file count
     * and total upload size.
     */
    public static List<ValidatedImage> validateAll(
            List<MultipartFile> files,
            MultiImageValidationPolicy policy
    ) {

        if (files == null || files.isEmpty()) {
            return List.of();
        }

        if (policy == null) {
            throw new IllegalArgumentException(
                    "Multi-image validation policy cannot be null."
            );
        }

        if (files.size() > policy.maxAttachments()) {
            throw badRequest(
                    "Maximum "
                            + policy.maxAttachments()
                            + " attachments are allowed."
            );
        }

        List<ValidatedImage> validatedImages =
                new ArrayList<>();

        long totalSize = 0;

        for (MultipartFile file : files) {

            ValidatedImage validatedImage =
                    validate(file, policy.imagePolicy());

            // Overflow-safe total size check.
            if (validatedImage.sizeBytes()
                    > policy.maxTotalSizeBytes() - totalSize) {

                throw payloadTooLarge(
                        "Total attachment size exceeds the maximum allowed size."
                );
            }

            totalSize += validatedImage.sizeBytes();

            validatedImages.add(validatedImage);
        }

        return List.copyOf(validatedImages);
    }

    /**
     * Detects an image format from the file signature.
     */
    public static ImageFormat detectFormat(byte[] data) {

        if (data == null || data.length == 0) {
            return null;
        }

        if (isJpeg(data)) {
            return ImageFormat.JPEG;
        }

        if (isPng(data)) {
            return ImageFormat.PNG;
        }

        if (isWebp(data)) {
            return ImageFormat.WEBP;
        }

        if (isGif(data)) {
            return ImageFormat.GIF;
        }

        return null;
    }

    private static void validateContentType(
            MultipartFile file,
            ImageFormat detectedFormat
    ) {

        String contentType = file.getContentType();

        if (contentType == null || contentType.isBlank()) {
            throw unsupportedMediaType(
                    "Image content type is missing."
            );
        }

        String normalizedContentType =
                contentType.trim().toLowerCase(Locale.ROOT);

        boolean matches = switch (detectedFormat) {

            case JPEG -> JPEG_MIME_TYPES.contains(normalizedContentType);

            case PNG -> PNG_MIME_TYPES.contains(normalizedContentType);

            case WEBP -> WEBP_MIME_TYPES.contains(normalizedContentType);

            case GIF -> GIF_MIME_TYPES.contains(normalizedContentType);
        };

        if (!matches) {
            throw unsupportedMediaType(
                    "Image content does not match the declared content type."
            );
        }
    }

    private static void validateExtension(
            MultipartFile file,
            ImageFormat detectedFormat
    ) {

        String filename = file.getOriginalFilename();

        if (filename == null || filename.isBlank()) {
            throw badRequest(
                    "Image filename is missing."
            );
        }

        String extension = extractExtension(filename);

        if (extension == null) {
            throw badRequest(
                    "Invalid image file extension."
            );
        }

        boolean matches = detectedFormat.allowedExtensions()
                .contains(extension.toLowerCase(Locale.ROOT));

        if (!matches) {
            throw unsupportedMediaType(
                    "Image extension does not match the file content."
            );
        }
    }

    private static String extractExtension(String filename) {

        if (filename == null || filename.isBlank()) {
            return null;
        }

        String normalizedFilename = filename.trim();

        int lastSlash = Math.max(
                normalizedFilename.lastIndexOf('/'),
                normalizedFilename.lastIndexOf('\\')
        );

        // Prevent extracting an extension from a path segment.
        String basename = normalizedFilename.substring(lastSlash + 1);

        int lastDot = basename.lastIndexOf('.');

        if (lastDot <= 0 || lastDot == basename.length() - 1) {
            return null;
        }

        return basename.substring(lastDot + 1);
    }

    private static boolean isJpeg(byte[] data) {

        return data.length >= 3
                && (data[0] & 0xFF) == 0xFF
                && (data[1] & 0xFF) == 0xD8
                && (data[2] & 0xFF) == 0xFF;
    }

    private static boolean isPng(byte[] data) {

        return data.length >= 8
                && (data[0] & 0xFF) == 0x89
                && data[1] == 0x50
                && data[2] == 0x4E
                && data[3] == 0x47
                && data[4] == 0x0D
                && data[5] == 0x0A
                && data[6] == 0x1A
                && data[7] == 0x0A;
    }

    private static boolean isWebp(byte[] data) {

        return data.length >= 12
                && matchesAscii(data, 0, "RIFF")
                && matchesAscii(data, 8, "WEBP");
    }

    private static boolean isGif(byte[] data) {

        return data.length >= 6
                && (
                matchesAscii(data, 0, "GIF87a")
                        || matchesAscii(data, 0, "GIF89a")
        );
    }

    private static boolean matchesAscii(
            byte[] data,
            int offset,
            String expected
    ) {

        if (data.length < offset + expected.length()) {
            return false;
        }

        for (int i = 0; i < expected.length(); i++) {

            if (data[offset + i] != expected.charAt(i)) {
                return false;
            }
        }

        return true;
    }

    private static ResponseStatusException badRequest(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }

    private static ResponseStatusException payloadTooLarge(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.PAYLOAD_TOO_LARGE,
                message
        );
    }

    private static ResponseStatusException unsupportedMediaType(
            String message
    ) {

        return new ResponseStatusException(
                HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                message
        );
    }

    public enum ImageFormat {

        JPEG("image/jpeg", "jpg", Set.of("jpg", "jpeg")),
        PNG("image/png", "png", Set.of("png")),
        WEBP("image/webp", "webp", Set.of("webp")),
        GIF("image/gif", "gif", Set.of("gif"));

        private final String contentType;
        private final String extension;
        private final Set<String> allowedExtensions;

        ImageFormat(
                String contentType,
                String extension,
                Set<String> allowedExtensions
        ) {
            this.contentType = contentType;
            this.extension = extension;
            this.allowedExtensions = allowedExtensions;
        }

        public String contentType() {
            return contentType;
        }

        public String extension() {
            return extension;
        }

        public Set<String> allowedExtensions() {
            return allowedExtensions;
        }
    }

    public record ImageValidationPolicy(
            long maxFileSizeBytes,
            Set<ImageFormat> allowedFormats,
            boolean validateContentType,
            boolean validateExtension
    ) {

        public ImageValidationPolicy {
            if (maxFileSizeBytes <= 0
                    || maxFileSizeBytes >= Integer.MAX_VALUE) {

                throw new IllegalArgumentException(
                        "Maximum file size must be between 1 and Integer.MAX_VALUE - 1."
                );
            }
            if (allowedFormats == null || allowedFormats.isEmpty()) {
                throw new IllegalArgumentException(
                        "At least one image format must be allowed."
                );
            }

            allowedFormats = Set.copyOf(allowedFormats);
        }
    }

    public record MultiImageValidationPolicy(
            int maxAttachments,
            long maxTotalSizeBytes,
            ImageValidationPolicy imagePolicy
    ) {

        public MultiImageValidationPolicy {

            if (maxAttachments <= 0) {
                throw new IllegalArgumentException(
                        "Maximum attachments must be greater than zero."
                );
            }

            if (maxTotalSizeBytes <= 0) {
                throw new IllegalArgumentException(
                        "Maximum total size must be greater than zero."
                );
            }

            if (imagePolicy == null) {
                throw new IllegalArgumentException(
                        "Image policy cannot be null."
                );
            }
        }
    }

    public record ValidatedImage(
            String contentType,
            String extension,
            long sizeBytes,
            ImageFormat format,
            byte[] bytes
    ) {
    }
}
