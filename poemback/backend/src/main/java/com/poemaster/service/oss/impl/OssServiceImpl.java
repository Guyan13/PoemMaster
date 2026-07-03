package com.poemaster.service.oss.impl;

import com.aliyun.oss.OSS;
import com.aliyun.oss.OSSClientBuilder;
import com.aliyun.oss.model.GeneratePresignedUrlRequest;
import com.poemaster.config.OssProperties;
import com.poemaster.dto.oss.OssPresignedUrlResponse;
import com.poemaster.exception.BusinessException;
import com.poemaster.service.oss.OssService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.net.URL;
import java.util.Date;


@Service
@RequiredArgsConstructor
public class OssServiceImpl implements OssService {

    private final OssProperties ossProperties;

    @Override
    public OssPresignedUrlResponse generatePresignedUrl(String objectKey) {
        if (objectKey == null || objectKey.isBlank()) {
            throw new BusinessException("对象键不能为空");
        }
        validateConfig();

        OSS ossClient = createOssClient();

        try {
            Date expiration = new Date(System.currentTimeMillis()
                    + ossProperties.getExpireMinutes() * 60 * 1000L);
            GeneratePresignedUrlRequest request =
                    new GeneratePresignedUrlRequest(ossProperties.getBucket(), objectKey);
            request.setExpiration(expiration);
            URL url = ossClient.generatePresignedUrl(request);

            OssPresignedUrlResponse response = new OssPresignedUrlResponse();
            response.setObjectKey(objectKey);
            response.setPresignedUrl(url.toString());
            response.setCdnUrl(String.format("https://%s.%s/%s",
                    ossProperties.getBucket(), ossProperties.getEndpoint(), objectKey));
            response.setExpireSeconds(ossProperties.getExpireMinutes() * 60);
            return response;
        } finally {
            ossClient.shutdown();
        }
    }

    @Override
    public String upload(String objectKey, java.io.InputStream inputStream, long size, String contentType) {
        if (objectKey == null || objectKey.isBlank()) {
            throw new BusinessException("对象键不能为空");
        }
        validateConfig();

        OSS ossClient = createOssClient();
        try {
            com.aliyun.oss.model.ObjectMetadata metadata = new com.aliyun.oss.model.ObjectMetadata();
            metadata.setContentLength(size);
            if (contentType != null && !contentType.isBlank()) {
                metadata.setContentType(contentType);
            }
            ossClient.putObject(ossProperties.getBucket(), objectKey, inputStream, metadata);
            return String.format("https://%s.%s/%s",
                    ossProperties.getBucket(), ossProperties.getEndpoint(), objectKey);
        } finally {
            ossClient.shutdown();
        }
    }

    OSS createOssClient() {
        return new OSSClientBuilder().build(
                ossProperties.getEndpoint(),
                ossProperties.getAccessKeyId(),
                ossProperties.getAccessKeySecret());
    }

    private void validateConfig() {
        if (!hasText(ossProperties.getEndpoint())
                || !hasText(ossProperties.getBucket())
                || !hasText(ossProperties.getAccessKeyId())
                || !hasText(ossProperties.getAccessKeySecret())) {
            throw new BusinessException("OSS配置不完整，请联系管理员");
        }
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}
