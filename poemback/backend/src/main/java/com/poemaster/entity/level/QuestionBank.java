package com.poemaster.entity.level;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 棰樺簱瀹炰綋锛屽搴?poemaster_question_bank 琛ㄣ€?
 * 鍗曡〃璁捐锛岄€氳繃 (level, level_type) 缁勫悎绱㈠紩鏌ヨ锛屾€婚噺绾?000棰樸€?
 */
@Data
@TableName("poemaster_question_bank")
public class QuestionBank {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Integer level;
    private String levelType;
    private String questionType;
    private String category;
    private String content;
    private String options;
    private String answer;
    private Integer score;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
