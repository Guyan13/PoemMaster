package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鐪嬪浘鐚滆瘲鍘嗗彶璁板綍瀹炰綋锛屽搴?poemaster_guess_poem_history 琛ㄣ€?
 */
@Data
@TableName("poemaster_guess_poem_history")
public class GuessPoemHistory {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Integer totalQuestions;
    private Integer correctCount;
    private Integer score;
    private Integer durationSeconds;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
