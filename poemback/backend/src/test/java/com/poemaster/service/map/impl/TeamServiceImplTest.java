package com.poemaster.service.map.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.entity.map.Team;
import com.poemaster.entity.map.TeamMember;
import com.poemaster.entity.user.User;
import com.poemaster.exception.BusinessException;
import com.poemaster.mapper.map.TeamMapper;
import com.poemaster.mapper.map.TeamMemberMapper;
import com.poemaster.mapper.user.UserMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamServiceImplTest {

    @Mock
    private TeamMapper teamMapper;

    @Mock
    private TeamMemberMapper teamMemberMapper;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private TeamServiceImpl teamService;

    @Test
    void createTeam_success() {
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(teamMapper.insert(any(Team.class))).thenAnswer(inv -> {
            Team t = inv.getArgument(0);
            t.setId(1L);
            return 1;
        });
        when(teamMemberMapper.insert(any(TeamMember.class))).thenReturn(1);

        var result = teamService.createTeam(1L, "诗词小队");

        assertNotNull(result);
        assertEquals("诗词小队", result.getName());
        assertEquals(1L, result.getLeaderId());
        assertNotNull(result.getInviteCode());
        assertEquals(8, result.getInviteCode().length());
    }

    @Test
    void createTeam_alreadyInTeam_throws() {
        TeamMember exist = new TeamMember();
        exist.setId(1L);
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(exist);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.createTeam(1L, "诗词小队"));
        assertEquals(409, ex.getCode());
    }

    @Test
    void joinTeam_success() {
        Team team = new Team();
        team.setId(1L);
        team.setInviteCode("ABCD1234");
        team.setMaxMembers(5);

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(teamMemberMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);
        when(teamMemberMapper.insert(any(TeamMember.class))).thenReturn(1);

        teamService.joinTeam(2L, 1L, "ABCD1234");

        verify(teamMemberMapper).insert(any(TeamMember.class));
    }

    @Test
    void joinTeam_wrongInviteCode_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setInviteCode("ABCD1234");

        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.joinTeam(2L, 1L, "WRONG999"));
        assertEquals(400, ex.getCode());
    }

    @Test
    void joinTeam_fullTeam_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setInviteCode("ABCD1234");
        team.setMaxMembers(2);

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);
        when(teamMemberMapper.selectCount(any(LambdaQueryWrapper.class))).thenReturn(2L);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.joinTeam(2L, 1L, "ABCD1234"));
        assertEquals(400, ex.getCode());
    }

    @Test
    void leaveTeam_success() {
        TeamMember member = new TeamMember();
        member.setId(1L);
        member.setTeamId(1L);
        member.setUserId(1L);
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(2L);

        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(member);
        when(teamMapper.selectById(1L)).thenReturn(team);

        teamService.leaveTeam(1L);

        verify(teamMemberMapper).deleteById(1L);
    }

    @Test
    void leaveTeam_leader_throws() {
        TeamMember member = new TeamMember();
        member.setId(1L);
        member.setTeamId(1L);
        member.setUserId(1L);
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(member);
        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.leaveTeam(1L));
        assertEquals(400, ex.getCode());
    }

    @Test
    void updateTeam_leader_success() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        when(teamMapper.selectById(1L)).thenReturn(team);

        teamService.updateTeam(1L, 1L, "新名字");

        verify(teamMapper).updateById(any(Team.class));
    }

    @Test
    void updateTeam_notLeader_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(2L);

        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.updateTeam(1L, 1L, "新名字"));
        assertEquals(403, ex.getCode());
    }

    @Test
    void removeMember_leader_success() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);
        TeamMember member = new TeamMember();
        member.setId(2L);
        member.setUserId(2L);

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(member);

        teamService.removeMember(1L, 1L, 2L);

        verify(teamMemberMapper).deleteById(2L);
    }

    @Test
    void removeMember_self_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.removeMember(1L, 1L, 1L));
        assertEquals(400, ex.getCode());
    }

    @Test
    void transferLeadership_success() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        TeamMember oldLeader = new TeamMember();
        oldLeader.setId(1L);
        oldLeader.setUserId(1L);
        oldLeader.setRole("leader");
        TeamMember newLeader = new TeamMember();
        newLeader.setId(2L);
        newLeader.setUserId(2L);
        newLeader.setRole("member");

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectOne(argThat(q -> {
            LambdaQueryWrapper<TeamMember> wrapper = (LambdaQueryWrapper<TeamMember>) q;
            // 简单判断：通过wrapper的eq条件匹配，这里用any()所以只需返回对应值
            return true;
        }))).thenReturn(newLeader).thenReturn(oldLeader);

        teamService.transferLeadership(1L, 1L, 2L);

        verify(teamMapper).updateById(argThat(t -> t.getLeaderId().equals(2L)));
        verify(teamMemberMapper).updateById(argThat(m -> m.getUserId().equals(1L) && "member".equals(m.getRole())));
        verify(teamMemberMapper).updateById(argThat(m -> m.getUserId().equals(2L) && "leader".equals(m.getRole())));
    }

    @Test
    void transferLeadership_notLeader_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(2L);

        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.transferLeadership(1L, 1L, 3L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void transferLeadership_targetNotMember_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectOne(any(LambdaQueryWrapper.class))).thenReturn(null);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.transferLeadership(1L, 1L, 3L));
        assertEquals(404, ex.getCode());
    }

    @Test
    void dissolveTeam_success() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(1L);

        TeamMember member1 = new TeamMember();
        member1.setId(1L);
        member1.setUserId(1L);
        TeamMember member2 = new TeamMember();
        member2.setId(2L);
        member2.setUserId(2L);

        when(teamMapper.selectById(1L)).thenReturn(team);
        when(teamMemberMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(java.util.List.of(member1, member2));

        teamService.dissolveTeam(1L, 1L);

        verify(teamMemberMapper).deleteById(1L);
        verify(teamMemberMapper).deleteById(2L);
        verify(teamMapper).deleteById(1L);
    }

    @Test
    void dissolveTeam_notLeader_throws() {
        Team team = new Team();
        team.setId(1L);
        team.setLeaderId(2L);

        when(teamMapper.selectById(1L)).thenReturn(team);

        BusinessException ex = assertThrows(BusinessException.class,
                () -> teamService.dissolveTeam(1L, 1L));
        assertEquals(403, ex.getCode());
    }

    @Test
    void getTeamRankings_returnsPagedResult() {
        Page<Team> page = new Page<>(1, 10);
        page.setTotal(1);
        Team team = new Team();
        team.setId(1L);
        team.setName("强队");
        page.setRecords(java.util.List.of(team));

        when(teamMapper.selectPage(any(Page.class), any(LambdaQueryWrapper.class))).thenReturn(page);

        var result = teamService.getTeamRankings(1, 10);

        assertEquals(1, result.getTotal());
        assertEquals("强队", result.getRecords().get(0).getName());
    }
}
