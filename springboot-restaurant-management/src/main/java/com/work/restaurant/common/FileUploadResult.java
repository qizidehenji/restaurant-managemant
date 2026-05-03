package com.work.restaurant.common;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FileUploadResult {

    private String fileName;

    private String fileUrl;

    private String originalFileName;

    private Long fileSize;

    private String contentType;

    private String uploadTime;
}

