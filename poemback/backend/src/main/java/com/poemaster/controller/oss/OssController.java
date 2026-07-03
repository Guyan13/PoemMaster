package com.poemaster.controller.oss;

import com.poemaster.dto.Result;
import com.poemaster.dto.oss.OssPresignedUrlResponse;
import com.poemaster.service.oss.OssService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/oss")
@RequiredArgsConstructor
public class OssController {

    private final OssService ossService;

    @GetMapping("/presigned-url")
    public Result<OssPresignedUrlResponse> getPresignedUrl(
            @RequestParam String fileType,
            @RequestParam String ext) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        String objectKey = generateObjectKey(userId, fileType, ext);
        return Result.success(ossService.generatePresignedUrl(objectKey));
    }

    private String generateObjectKey(Long userId, String fileType, String ext) {
        String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMM"));
        String uuid = UUID.randomUUID().toString().replace("-", "");
        return String.format("%s/%d/%s/%s.%s", fileType, userId, date, uuid, ext);
    }
}
