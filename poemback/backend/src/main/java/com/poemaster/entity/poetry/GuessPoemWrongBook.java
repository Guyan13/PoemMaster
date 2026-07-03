package com.poemaster.entity.poetry;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 鐪嬪浘鐚滆瘲閿欓鏈疄浣擄紝瀵瑰簲 poemaster_guess_poem_wrong_book 琛ㄣ€?
 */
@Data
@TableName("poemaster_guess_poem_wrong_book")
public class GuessPoemWrongBook {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long poetryId;
    private String poetryTitle;
    private String userAnswer;
    private String correctAnswer;
    private String imageUrl;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
