package com.healthclaim.claim.feature.upload;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.healthclaim.claim.feature.upload.dto.UploadResponse;
import com.healthclaim.claim.shared.exception.FileUploadException;
import com.healthclaim.claim.shared.exception.InvalidFileException;

@Service
public class UploadService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("pdf", "jpg", "jpeg", "png");
    private static final long MAX_FILE_SIZE_BYTES = 10L * 1024 * 1024;

    private final Cloudinary cloudinary;

    public UploadService(Cloudinary cloudinary) {
        this.cloudinary = cloudinary;
    }

    public UploadResponse upload(MultipartFile file) {
        validateFile(file);
        return uploadFile(file);
    }

    public UploadResponse uploadFile(MultipartFile file) {
        String originalFileName = file.getOriginalFilename();
        try {
            Map<?, ?> result = cloudinary.uploader().upload(file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "auto",
                            "public_id", UUID.randomUUID().toString()));
            String fileUrl = (String) result.get("secure_url");
            return new UploadResponse(originalFileName, fileUrl);
        } catch (IOException e) {
            throw new FileUploadException("Không thể tải file lên, vui lòng thử lại sau", e);
        }
    }

    public void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new InvalidFileException("File không được để trống");
        }
        if (file.getSize() > MAX_FILE_SIZE_BYTES) {
            throw new InvalidFileException("Kích thước file vượt quá giới hạn cho phép (tối đa 10MB)");
        }
        String extension = getExtension(file.getOriginalFilename());
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new InvalidFileException("Định dạng file không hợp lệ, chỉ chấp nhận PDF, JPG, JPEG, PNG");
        }
    }

    private String getExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf('.') + 1).toLowerCase();
    }
}
