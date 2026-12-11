package com.hieu.order_tracking_system.service;

import com.hieu.order_tracking_system.dto.response.CloudinaryUploadResult;
import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {
    CloudinaryUploadResult uploadImage(MultipartFile file, String folder);
    void deleteImage(String publicId);
}
