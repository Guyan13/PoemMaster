package com.poemaster.entity.user;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.Instant;
import java.time.LocalDate;

/**
 * 鐢ㄦ埛瀹炰綋锛屽搴?poemaster_user 琛ㄣ€?
 * 涓轰粈涔堢敤 LocalDateTime 鑰岄潪 Instant锛氫笌 PostgreSQL TIMESTAMPTZ 鏄犲皠鏇寸洿瑙傦紝绗﹀悎鍥㈤槦寮€鍙戜範鎯€?
 */
@Data
@TableName("poemaster_user")
public class User {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;
    private String nickname;
    private String passwordHash;
    private String avatarUrl;
    private String phone;
    private String email;

    /** 0鏈煡 1鐢?2濂?*/
    private Integer gender;

    private LocalDate birthday;

    /** 0绂佺敤 1姝ｅ父 */
    private Integer status;

    /** 褰撳墠杩囩骇绛夌骇 1-10锛堟渶杩戞椿璺冪増鏈殑绛夌骇锛屽吋瀹瑰瓧娈碉級 */
    private Integer level;

    /** professional|international锛堟渶杩戞椿璺冪殑鐗堟湰锛屽吋瀹瑰瓧娈碉級 */
    private String levelType;

    /** professional 鐗堟湰褰撳墠杩囩骇绛夌骇 1-10 */
    private Integer professionalLevel;

    /** international 鐗堟湰褰撳墠杩囩骇绛夌骇 1-10 */
    private Integer internationalLevel;

    private Integer totalPoints;

    @TableField(fill = FieldFill.INSERT)
    private Instant createdAt;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Instant updatedAt;
    @TableField("deleted")
    private Integer deleted;
}
