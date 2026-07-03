package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.map.TeamMemberResponse;
import com.poemaster.dto.map.TeamResponse;
import com.poemaster.entity.map.Team;
import com.poemaster.entity.map.TeamMember;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.TeamMapper;
import com.poemaster.mapper.map.TeamMemberMapper;
import com.poemaster.mapper.user.UserMapper;
import com.poemaster.service.map.TeamService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TeamServiceImpl implements TeamService {

    private static final String INVITE_CODE_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
    private static final int INVITE_CODE_LENGTH = 8;
    private static final int DEFAULT_MAX_MEMBERS = 5;

    private final TeamMapper teamMapper;
    private final TeamMemberMapper teamMemberMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TeamResponse createTeam(Long userId, String name) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("团队名称不能为空");
        }
        // 校验用户是否已在其他团队
        TeamMember exist = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, userId));
        if (exist != null) {
            throw new BusinessException(409, "您已加入其他团队，请先退出");
        }

        Team team = new Team();
        team.setName(name.trim());
        team.setInviteCode(generateInviteCode());
        team.setLeaderId(userId);
        team.setMaxMembers(DEFAULT_MAX_MEMBERS);
        team.setTotalPoints(0);
        teamMapper.insert(team);

        TeamMember member = new TeamMember();
        member.setTeamId(team.getId());
        member.setUserId(userId);
        member.setRole("leader");
        teamMemberMapper.insert(member);

        return convertTeam(team, List.of(member));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void joinByInviteCode(Long userId, String inviteCode) {
        Team team = teamMapper.selectOne(
                new LambdaQueryWrapper<Team>()
                        .eq(Team::getInviteCode, inviteCode));
        if (team == null) {
            throw new BusinessException(404, "邀请码无效或队伍不存在");
        }
        joinTeam(userId, team.getId(), inviteCode);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void joinTeam(Long userId, Long teamId, String inviteCode) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException(404, "团队不存在");
        }
        if (!team.getInviteCode().equalsIgnoreCase(inviteCode)) {
            throw new BusinessException(400, "邀请码错误");
        }

        // 校验用户是否已在其他团队
        TeamMember exist = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, userId));
        if (exist != null) {
            throw new BusinessException(409, "您已加入其他团队，请先退出");
        }

        // 校验人数上限
        long count = teamMemberMapper.selectCount(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId));
        if (count >= team.getMaxMembers()) {
            throw new BusinessException(400, "团队人数已满");
        }

        TeamMember member = new TeamMember();
        member.setTeamId(teamId);
        member.setUserId(userId);
        member.setRole("member");
        teamMemberMapper.insert(member);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveTeam(Long userId) {
        TeamMember member = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, userId));
        if (member == null) {
            throw new BusinessException(404, "您不在任何团队中");
        }

        Team team = teamMapper.selectById(member.getTeamId());
        if (team != null && team.getLeaderId().equals(userId)) {
            throw new BusinessException(400, "队长不能直接退出，请先转让队长或解散团队");
        }

        teamMemberMapper.deleteById(member.getId());
    }

    @Override
    public TeamResponse getMyTeam(Long userId) {
        TeamMember member = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getUserId, userId));
        if (member == null) {
            return null;
        }
        return getTeamDetail(member.getTeamId());
    }

    @Override
    public TeamResponse getTeamDetail(Long teamId) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException(404, "团队不存在");
        }
        List<TeamMember> members = teamMemberMapper.selectList(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId));
        return convertTeam(team, members);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateTeam(Long userId, Long teamId, String name) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException(404, "团队不存在");
        }
        if (!team.getLeaderId().equals(userId)) {
            throw new BusinessException(403, "只有队长可以修改团队信息");
        }
        team.setName(name.trim());
        teamMapper.updateById(team);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeMember(Long leaderId, Long teamId, Long memberUserId) {
        Team team = validateTeamAndLeader(leaderId, teamId);
        if (leaderId.equals(memberUserId)) {
            throw new BusinessException(400, "不能移除自己");
        }

        TeamMember member = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId)
                        .eq(TeamMember::getUserId, memberUserId));
        if (member == null) {
            throw new BusinessException(404, "该成员不在团队中");
        }
        teamMemberMapper.deleteById(member.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void transferLeadership(Long leaderId, Long teamId, Long newLeaderId) {
        Team team = validateTeamAndLeader(leaderId, teamId);
        if (leaderId.equals(newLeaderId)) {
            throw new BusinessException(400, "不能转让给自己");
        }

        TeamMember newLeader = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId)
                        .eq(TeamMember::getUserId, newLeaderId));
        if (newLeader == null) {
            throw new BusinessException(404, "该用户不在团队中");
        }

        // 更新团队队长
        team.setLeaderId(newLeaderId);
        teamMapper.updateById(team);

        // 更新角色
        TeamMember oldLeader = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId)
                        .eq(TeamMember::getUserId, leaderId));
        if (oldLeader != null) {
            oldLeader.setRole("member");
            teamMemberMapper.updateById(oldLeader);
        }
        newLeader.setRole("leader");
        teamMemberMapper.updateById(newLeader);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dissolveTeam(Long leaderId, Long teamId) {
        Team team = validateTeamAndLeader(leaderId, teamId);

        // 逻辑删除所有成员
        List<TeamMember> members = teamMemberMapper.selectList(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId));
        for (TeamMember member : members) {
            teamMemberMapper.deleteById(member.getId());
        }

        // 逻辑删除团队
        teamMapper.deleteById(team.getId());
    }

    private Team validateTeamAndLeader(Long leaderId, Long teamId) {
        Team team = teamMapper.selectById(teamId);
        if (team == null) {
            throw new BusinessException(404, "团队不存在");
        }
        if (!team.getLeaderId().equals(leaderId)) {
            throw new BusinessException(403, "只有队长可以执行此操作");
        }
        return team;
    }

    @Override
    public IPage<TeamResponse> getTeamRankings(long page, long size) {
        Page<Team> pageParam = new Page<>(page, size);
        IPage<Team> teamPage = teamMapper.selectPage(pageParam,
                new LambdaQueryWrapper<Team>()
                        .orderByDesc(Team::getTotalPoints));
        return teamPage.convert(t -> convertTeam(t, List.of()));
    }

    private String generateInviteCode() {
        SecureRandom random = new SecureRandom();
        StringBuilder sb = new StringBuilder(INVITE_CODE_LENGTH);
        for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
            sb.append(INVITE_CODE_CHARS.charAt(random.nextInt(INVITE_CODE_CHARS.length())));
        }
        return sb.toString();
    }

    private TeamResponse convertTeam(Team team, List<TeamMember> members) {
        TeamResponse r = new TeamResponse();
        r.setId(team.getId());
        r.setName(team.getName());
        r.setInviteCode(team.getInviteCode());
        r.setLeaderId(team.getLeaderId());
        r.setMaxMembers(team.getMaxMembers());
        r.setTotalPoints(team.getTotalPoints());
        r.setCreatedAt(team.getCreatedAt());
        r.setMembers(members.stream().map(this::convertMember).collect(Collectors.toList()));
        return r;
    }

    private TeamMemberResponse convertMember(TeamMember member) {
        TeamMemberResponse r = new TeamMemberResponse();
        r.setUserId(member.getUserId());
        r.setRole(member.getRole());
        r.setJoinedAt(member.getJoinedAt());

        User user = userMapper.selectById(member.getUserId());
        if (user != null) {
            r.setUsername(user.getUsername());
            r.setNickname(user.getNickname());
            r.setAvatarUrl(user.getAvatarUrl());
        }
        return r;
    }

    @Override
    public void inviteMember(Long leaderId, Long teamId, Long userId) {
        Team team = teamMapper.selectById(teamId);
        if (team == null || team.getDeleted() == 1) {
            throw new BusinessException("队伍不存在");
        }
        if (!team.getLeaderId().equals(leaderId)) {
            throw new BusinessException(403, "只有队长可以邀请成员");
        }
        long count = teamMemberMapper.selectCount(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId));
        if (count >= team.getMaxMembers()) {
            throw new BusinessException("队伍已满");
        }
        TeamMember exist = teamMemberMapper.selectOne(
                new LambdaQueryWrapper<TeamMember>()
                        .eq(TeamMember::getTeamId, teamId)
                        .eq(TeamMember::getUserId, userId));
        if (exist != null) {
            throw new BusinessException("该用户已在队伍中");
        }
        TeamMember member = new TeamMember();
        member.setTeamId(teamId);
        member.setUserId(userId);
        member.setRole("member");
        member.setJoinedAt(LocalDateTime.now());
        teamMemberMapper.insert(member);
    }
}
