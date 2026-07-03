package com.poemaster.service.oss;

import com.poemaster.dto.oss.OssPresignedUrlResponse;

public interface OssService {

    /**
     * 生成OSS直传预签名URL。
     *
     * @param objectKey 对象键，如 user/1/202406/xxx.jpg
     * @return 预签名URL及访问地址
     */
    OssPresignedUrlResponse generatePresignedUrl(String objectKey);

    /**
     * 直接上传文件到OSS。
     *
     * @param objectKey   对象键
     * @param inputStream 文件输入流
     * @param size        文件大小
     * @param contentType 内容类型
     * @return 文件访问URL
     */
    String upload(String objectKey, java.io.InputStream inputStream, long size, String contentType);
}
