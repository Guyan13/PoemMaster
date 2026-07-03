package com.poemaster.entity.contest;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_contest")
public class Contest {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;
    private String season;
    private String stage;
    private String description;
    private LocalDateTime registrationStart;
    private LocalDateTime registrationEnd;
    private LocalDateTime contestStart;
    private LocalDateTime contestEnd;
    private LocalDateTime semifinalStart;
    private LocalDateTime semifinalEnd;
    private LocalDateTime finalStart;
    private LocalDateTime finalEnd;
    private Integer maxParticipants;
    private Integer entryFeePoints;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
