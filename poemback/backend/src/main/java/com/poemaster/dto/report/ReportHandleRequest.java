package com.poemaster.dto.report;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportHandleRequest {

    @NotBlank(message = "处理结果状态不能为空")
    private String status;

    @Size(max = 512, message = "处理结果说明不能超过512字")
    private String result;
}
