package com.poemaster.service.oss.impl;

import com.aliyun.oss.OSS;
import com.poemaster.config.OssProperties;
import com.poemaster.dto.oss.OssPresignedUrlResponse;
import com.poemaster.exception.BusinessException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.URL;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OssServiceImplTest {

    @Mock
    private OssProperties ossProperties;

    @Spy
    @InjectMocks
    private OssServiceImpl ossService;

    @Test
    void generatePresignedUrl_emptyObjectKey_throws() {
        BusinessException ex = assertThrows(BusinessException.class,
                () -> ossService.generatePresignedUrl(""));
        assertEquals("对象键不能为空", ex.getMessage());
    }

    @Test
    void generatePresignedUrl_incompleteConfig_throws() {
        when(ossProperties.getEndpoint()).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> ossService.generatePresignedUrl("test.jpg"));
        assertEquals("OSS配置不完整，请联系管理员", ex.getMessage());
    }

    @Test
    void generatePresignedUrl_success() throws Exception {
        when(ossProperties.getEndpoint()).thenReturn("oss-cn-hangzhou.aliyuncs.com");
        when(ossProperties.getBucket()).thenReturn("poemaster");
        when(ossProperties.getAccessKeyId()).thenReturn("ak");
        when(ossProperties.getAccessKeySecret()).thenReturn("sk");
        when(ossProperties.getExpireMinutes()).thenReturn(5);

        OSS mockOss = mock(OSS.class);
        when(mockOss.generatePresignedUrl(any())).thenReturn(new URL("https://poemaster.oss-cn-hangzhou.aliyuncs.com/test.jpg?OSSAccessKeyId=xxx"));
        doNothing().when(mockOss).shutdown();
        doReturn(mockOss).when(ossService).createOssClient();

        OssPresignedUrlResponse response = ossService.generatePresignedUrl("test.jpg");

        assertNotNull(response);
        assertEquals("test.jpg", response.getObjectKey());
        assertTrue(response.getPresignedUrl().contains("poemaster.oss-cn-hangzhou.aliyuncs.com"));
        assertEquals(300, response.getExpireSeconds());
    }
}
