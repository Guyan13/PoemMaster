package com.poemaster.dto.user;

import jakarta.validation.constraints.Size;
import lombok.Data;
import java.time.LocalDate;

@Data
public class UserUpdateRequest {

    @Size(max = 64, message = "昵称最多64位")
    private String nickname;

    private String avatarUrl;

    private String avatarText;

    @Size(max = 140, message = "个性签名最多140位")
    private String signature;

    private Integer gender;

    private LocalDate birthday;
}
