package com.poemaster.dto.map;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * @author PoemasterTeam
 */
@Data
public class JoinTeamRequest {

    @NotBlank(message = "邀请码不能为空")
    private String inviteCode;
}
