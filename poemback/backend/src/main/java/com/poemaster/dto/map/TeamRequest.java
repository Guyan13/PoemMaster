package com.poemaster.dto.map;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * @author PoemasterTeam
 */
@Data
public class TeamRequest {

    @NotBlank(message = "团队名称不能为空")
    private String name;

    @NotNull(message = "最大成员数不能为空")
    private Integer maxMembers = 5;
}
