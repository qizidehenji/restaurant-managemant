package com.work.restaurant.util;

import com.aliyun.oss.OSS;
import com.aliyun.oss.model.ObjectMetadata;
import com.aliyun.oss.model.PutObjectRequest;
import com.work.restaurant.common.FileUploadDTO;
import com.work.restaurant.common.FileUploadResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
public class OssUtil {

    @Value("${aliyun.oss.bucketName}")
    private String bucketName;

    @Value("${aliyun.oss.urlPrefix}")
    private String urlPrefix;

    @Value("${aliyun.oss.max-file-size:10485760}")
    private long maxFileSize;

    @Value("${aliyun.oss.allowed-image-types:jpg,jpeg,png,gif,bmp,webp}")
    private String allowedImageTypes;

    @Value("${aliyun.oss.allowed-file-types:jpg,jpeg,png,gif,bmp,webp,pdf,doc,docx,xls,xlsx,txt}")
    private String allowedFileTypes;

    private final OSS ossClient;

    private static final List<String> IMAGE_TYPES;
    private static final List<String> FILE_TYPES;

    static {
        IMAGE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp");
        FILE_TYPES = Arrays.asList("jpg", "jpeg", "png", "gif", "bmp", "webp", "pdf", "doc", "docx", "xls", "xlsx", "txt");
    }

    public OssUtil(OSS ossClient) {
        this.ossClient = ossClient;
    }

    /**
     * 上传文件到阿里云OSS（简化版）
     * @param file 上传的文件
     * @return 文件的OSS访问地址
     */
    public String uploadFile(MultipartFile file) {
        FileUploadResult result = uploadFileWithResult(file, "");
        return result.getFileUrl();
    }

    /**
     * 上传文件到阿里云OSS（指定路径）
     * @param file 上传的文件
     * @param customPath 自定义路径
     * @return 文件的OSS访问地址
     */
    public String uploadFile(MultipartFile file, String customPath) {
        FileUploadResult result = uploadFileWithResult(file, customPath);
        return result.getFileUrl();
    }

    /**
     * 上传文件并返回详细结果
     * @param file 上传的文件
     * @param customPath 自定义路径
     * @return 文件上传结果对象
     */
    public FileUploadResult uploadFileWithResult(MultipartFile file, String customPath) {
        try {
            validateFile(file);

            String originalFilename = file.getOriginalFilename();
            String fileType = getFileExtension(originalFilename);
            String fileName = generateFileName(fileType);
            String filePath = buildFilePath(customPath, fileName);

            ObjectMetadata metadata = createObjectMetadata(file, fileType);

            InputStream inputStream = file.getInputStream();
            PutObjectRequest putObjectRequest = new PutObjectRequest(bucketName, filePath, inputStream, metadata);
            ossClient.putObject(putObjectRequest);

            String fileUrl = urlPrefix + filePath;

            log.info("文件上传成功: {}, 大小: {} bytes, 类型: {}", fileUrl, file.getSize(), file.getContentType());

            return FileUploadResult.builder()
                    .fileName(fileName)
                    .fileUrl(fileUrl)
                    .originalFileName(originalFilename)
                    .fileSize(file.getSize())
                    .contentType(file.getContentType())
                    .uploadTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")))
                    .build();

        } catch (Exception e) {
            log.error("文件上传失败: {}", e.getMessage(), e);
            throw new RuntimeException("文件上传到OSS失败：" + e.getMessage());
        }
    }

    /**
     * 使用DTO上传文件
     * @param uploadDTO 文件上传DTO
     * @return 文件上传结果对象
     */
    public FileUploadResult uploadFileWithDTO(FileUploadDTO uploadDTO) {
        return uploadFileWithResult(uploadDTO.getFile(), uploadDTO.getCustomPath());
    }

    /**
     * 删除OSS上的文件
     * @param fileUrl 文件的OSS访问地址
     */
    public void deleteFile(String fileUrl) {
        try {
            String filePath = extractFilePath(fileUrl);
            ossClient.deleteObject(bucketName, filePath);
            log.info("文件删除成功: {}", filePath);
        } catch (Exception e) {
            log.error("文件删除失败: {}", e.getMessage(), e);
            throw new RuntimeException("删除OSS文件失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除OSS上的文件
     * @param fileUrls 文件的OSS访问地址列表
     */
    public void deleteFiles(List<String> fileUrls) {
        for (String fileUrl : fileUrls) {
            try {
                deleteFile(fileUrl);
            } catch (Exception e) {
                log.warn("批量删除时部分文件删除失败: {}, 错误: {}", fileUrl, e.getMessage());
            }
        }
    }

    /**
     * 验证文件
     */
    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("上传文件不能为空");
        }

        if (file.getSize() > maxFileSize) {
            throw new RuntimeException("文件大小超过限制，最大允许: " + (maxFileSize / 1024 / 1024) + "MB");
        }

        String fileType = getFileExtension(file.getOriginalFilename());
        if (!isAllowedFileType(fileType)) {
            throw new RuntimeException("不支持的文件类型: " + fileType);
        }
    }

    /**
     * 生成唯一文件名
     */
    private String generateFileName(String fileType) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmssSSS"));
        String uuid = UUID.randomUUID().toString().replace("-", "").substring(0, 8);
        return timestamp + "_" + uuid + "." + fileType;
    }

    /**
     * 构建文件存储路径
     */
    private String buildFilePath(String customPath, String fileName) {
        String datePath = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd/"));

        if (customPath != null && !customPath.isEmpty()) {
            if (!customPath.endsWith("/")) {
                customPath += "/";
            }
            return customPath + datePath + fileName;
        }

        return "uploads/" + datePath + fileName;
    }

    /**
     * 创建对象元数据
     */
    private ObjectMetadata createObjectMetadata(MultipartFile file, String fileType) {
        ObjectMetadata metadata = new ObjectMetadata();
        metadata.setContentLength(file.getSize());
        metadata.setContentType(file.getContentType());

        if (isImageType(fileType)) {
            metadata.addUserMetadata("type", "image");
        } else {
            metadata.addUserMetadata("type", "file");
        }

        return metadata;
    }

    /**
     * 获取文件扩展名
     */
    private String getFileExtension(String fileName) {
        if (fileName == null || fileName.lastIndexOf(".") == -1) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf(".") + 1).toLowerCase();
    }

    /**
     * 判断是否为图片类型
     */
    private boolean isImageType(String fileType) {
        return IMAGE_TYPES.contains(fileType.toLowerCase());
    }

    /**
     * 判断是否为允许的文件类型
     */
    private boolean isAllowedFileType(String fileType) {
        return FILE_TYPES.contains(fileType.toLowerCase());
    }

    /**
     * 从URL中提取文件路径
     */
    private String extractFilePath(String fileUrl) {
        if (fileUrl.startsWith(urlPrefix)) {
            return fileUrl.substring(urlPrefix.length());
        }
        return fileUrl;
    }
}
