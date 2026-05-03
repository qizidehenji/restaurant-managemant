package com.work.restaurant.common;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class FileUploadDTO {

    private MultipartFile file;

    private String customPath;

    private Boolean enableCompression;

    public FileUploadDTO() {
        this.enableCompression = false;
    }

    public FileUploadDTO(MultipartFile file) {
        this.file = file;
        this.customPath = "";
        this.enableCompression = false;
    }

    public FileUploadDTO(MultipartFile file, String customPath) {
        this.file = file;
        this.customPath = customPath;
        this.enableCompression = false;
    }
}
