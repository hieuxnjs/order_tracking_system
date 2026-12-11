package com.hieu.order_tracking_system.service.impl;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.hieu.order_tracking_system.dto.response.CloudinaryUploadResult;
import com.hieu.order_tracking_system.exception.ApplicationException;
import com.hieu.order_tracking_system.exception.ErrorCode;
import com.hieu.order_tracking_system.service.CloudinaryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class CloudinaryServiceImpl implements CloudinaryService {

    private static final String ROOT_FOLDER = "order-tracking";
    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private final Cloudinary cloudinary;

    @Override
    public CloudinaryUploadResult uploadImage(MultipartFile file, String folder) {
        validateImageFile(file);

        String targetFolder = StringUtils.hasText(folder)
                ? ROOT_FOLDER + "/" + folder.trim()
                : ROOT_FOLDER;

        try {
            Map<?, ?> uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", targetFolder,
                            "resource_type", "image"
                    )
            );

            String secureUrl = String.valueOf(uploadResult.get("secure_url"));
            String publicId = String.valueOf(uploadResult.get("public_id"));

            log.info("Uploaded image to Cloudinary successfully. publicId={}", publicId);
            return new CloudinaryUploadResult(secureUrl, publicId);
        } catch (IOException ex) {
            log.error("Failed to upload image to Cloudinary", ex);
            throw new ApplicationException(ErrorCode.FILE_UPLOAD_FAILED, "Không thể tải ảnh lên Cloudinary", ex);
        }
    }

    @Override
    public void deleteImage(String publicId) {
        if (!StringUtils.hasText(publicId)) {
            return;
        }
        try {
            Map<?, ?> result = cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.asMap("resource_type", "image")
            );
            log.info("Deleted image on Cloudinary. publicId={}, result={}", publicId, result.get("result"));
        } catch (IOException ex) {
            // Chỉ ghi log cảnh báo để không làm rollback giao dịch DB chính nếu xóa ảnh cũ bị lỗi mạng
            log.warn("Failed to delete image on Cloudinary. publicId={}", publicId, ex);
        }
    }

    private void validateImageFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new ApplicationException(ErrorCode.VALIDATION_FAILED, "Tệp ảnh không được để trống");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new ApplicationException(ErrorCode.FILE_TOO_LARGE);
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new ApplicationException(
                    ErrorCode.VALIDATION_FAILED,
                    "Chỉ hỗ trợ định dạng ảnh JPG, PNG hoặc WEBP"
            );
        }
    }
}
