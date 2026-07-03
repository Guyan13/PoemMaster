package com.poemaster.dto.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportRequest {

    @NotBlank(message = "举报原因不能为空")
    private String reasonType;

    @Size(max = 512, message = "补充描述不能超过512字")
    private String description;

    /** 用于通用举报接口 */
    private String targetType;

    /** 用于通用举报接口 */
    private Long targetId;
}
