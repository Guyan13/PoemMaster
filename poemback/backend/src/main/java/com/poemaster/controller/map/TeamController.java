package com.poemaster.controller.map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.poemaster.dto.Result;
import com.poemaster.dto.map.TeamResponse;
import com.poemaster.service.map.TeamService;
import com.poemaster.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/map/teams")
@RequiredArgsConstructor
public class TeamController {

    private final TeamService teamService;

    @PostMapping
    public Result<TeamResponse> createTeam(@RequestParam String name) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(teamService.createTeam(userId, name));
    }

    @PostMapping("/join-by-code")
    public Result<Void> joinByCode(@RequestBody Map<String, Object> body) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        String inviteCode = String.valueOf(body.getOrDefault("inviteCode", ""));
        teamService.joinByInviteCode(userId, inviteCode);
        return Result.success(null);
    }

    @PostMapping("/{teamId}/join")
    public Result<Void> joinTeam(@PathVariable Long teamId, @RequestParam String inviteCode) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.joinTeam(userId, teamId, inviteCode);
        return Result.success(null);
    }

    @PostMapping("/leave")
    public Result<Void> leaveTeam() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.leaveTeam(userId);
        return Result.success(null);
    }

    @GetMapping("/my")
    public Result<TeamResponse> getMyTeam() {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        return Result.success(teamService.getMyTeam(userId));
    }

    @GetMapping("/{teamId}")
    public Result<TeamResponse> getTeamDetail(@PathVariable Long teamId) {
        return Result.success(teamService.getTeamDetail(teamId));
    }

    @PutMapping
    public Result<Void> updateTeam(@RequestParam Long teamId, @RequestParam String name) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.updateTeam(userId, teamId, name);
        return Result.success(null);
    }

    @PostMapping("/remove")
    public Result<Void> removeMember(@RequestParam Long teamId, @RequestParam Long memberUserId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.removeMember(userId, teamId, memberUserId);
        return Result.success(null);
    }

    @PostMapping("/{teamId}/transfer")
    public Result<Void> transferLeadership(@PathVariable Long teamId, @RequestParam Long newLeaderId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.transferLeadership(userId, teamId, newLeaderId);
        return Result.success(null);
    }

    @PostMapping("/{teamId}/dissolve")
    public Result<Void> dissolveTeam(@PathVariable Long teamId) {
        Long userId = SecurityUtil.getCurrentUserIdOrThrow();
        teamService.dissolveTeam(userId, teamId);
        return Result.success(null);
    }

    @GetMapping
    public Result<IPage<TeamResponse>> getTeamRankings(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size) {
        return Result.success(teamService.getTeamRankings(page, size));
    }

    @PostMapping("/invite")
    public Result<Void> inviteMember(@RequestBody Map<String, Object> body) {
        Long leaderId = SecurityUtil.getCurrentUserIdOrThrow();
        Long userId = Long.valueOf(String.valueOf(body.get("userId")));
        Long teamId = body.containsKey("teamId") && body.get("teamId") != null
                ? Long.valueOf(String.valueOf(body.get("teamId"))) : null;
        teamService.inviteMember(leaderId, teamId, userId);
        return Result.success(null);
    }
}
