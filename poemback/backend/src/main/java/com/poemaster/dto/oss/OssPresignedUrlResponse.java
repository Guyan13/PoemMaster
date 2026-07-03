package com.poemaster.dto.oss;

import lombok.Data;

@Data
public class OssPresignedUrlResponse {

    private String objectKey;
    private String presignedUrl;
    private String cdnUrl;
    private int expireSeconds;
}
