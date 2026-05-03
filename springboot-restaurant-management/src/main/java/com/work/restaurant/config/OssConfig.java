package com.work.restaurant.config;

import com.aliyun.oss.ClientBuilderConfiguration;
import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class OssConfig {

    @Value("${aliyun.oss.endpoint}")
    private String endpoint;

    @Value("${aliyun.oss.accessKeyId}")
    private String accessKeyId;

    @Value("${aliyun.oss.accessKeySecret}")
    private String accessKeySecret;

    @Value("${aliyun.oss.max-connections:100}")
    private int maxConnections;

    @Value("${aliyun.oss.connection-timeout:5000}")
    private int connectionTimeout;

    @Value("${aliyun.oss.socket-timeout:5000}")
    private int socketTimeout;

    @Value("${aliyun.oss.max-error-retry:3}")
    private int maxErrorRetry;

    @Value("${aliyun.oss.validate-credentials:true}")
    private boolean validateCredentials;

    private volatile OSS ossClient;

    /**
     * 创建并配置OSS客户端，支持连接池和高级配置
     */
    @Bean
    public OSS ossClient() {
        if (ossClient == null) {
            synchronized (this) {
                if (ossClient == null) {
                    log.info("初始化阿里云OSS客户端...");
                    try {
                        ClientBuilderConfiguration conf = new ClientBuilderConfiguration();

                        // 连接池配置
                        conf.setMaxConnections(maxConnections);
                        conf.setConnectionTimeout(connectionTimeout);
                        conf.setSocketTimeout(socketTimeout);
                        conf.setMaxErrorRetry(maxErrorRetry);

                        // 启用CNAME支持
                        conf.setSupportCname(true);

                        // 设置SLD（二级域名）验证
                        conf.setSLDEnabled(false);

                        // 开启连接空闲检测
                        conf.setIdleConnectionTime(60000);

                        // 创建OSS客户端
                        ossClient = new OSSClientBuilder().build(endpoint, accessKeyId, accessKeySecret, conf);

                        // 验证凭证（可选）
                        if (validateCredentials) {
                            validateOssConnection(ossClient);
                        }

                        log.info("阿里云OSS客户端初始化成功");
                    } catch (Exception e) {
                        log.error("阿里云OSS客户端初始化失败", e);
                        throw new RuntimeException("OSS客户端初始化失败: " + e.getMessage(), e);
                    }
                }
            }
        }
        return ossClient;
    }

    /**
     * 验证OSS连接是否正常
     */
    private void validateOssConnection(OSS client) {
        try {
            // 尝试获取bucket列表来验证连接
            client.listBuckets();
            log.info("OSS连接验证成功");
        } catch (Exception e) {
            log.warn("OSS连接验证失败: {}", e.getMessage());
        }
    }

    /**
     * 应用关闭时优雅地关闭OSS客户端
     */
    @PreDestroy
    public void destroy() {
        if (ossClient != null) {
            log.info("正在关闭阿里云OSS客户端...");
            try {
                ossClient.shutdown();
                log.info("阿里云OSS客户端已关闭");
            } catch (Exception e) {
                log.error("关闭阿里云OSS客户端时发生错误", e);
            }
        }
    }

    /**
     * 获取OSS客户端状态
     */
    public boolean isOssClientAvailable() {
        return ossClient != null;
    }
}
