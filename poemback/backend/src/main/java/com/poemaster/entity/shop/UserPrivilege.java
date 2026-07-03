package com.poemaster.entity.shop;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("poemaster_user_privilege")
public class UserPrivilege {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;
    private Long itemId;
    private String privilegeType;
    private LocalDateTime expireAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdAt;
    @TableField("deleted")
    private Integer deleted;
}
