package com.poemaster.controller.map;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.poemaster.dto.Result;
import com.poemaster.dto.map.TeamResponse;
import com.poemaster.service.map.TeamService;
import com.poemaster.util.SecurityUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TeamControllerTest {

    @Mock
    private TeamService teamService;

    @InjectMocks
    private TeamController teamController;

    @Test
    void createTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            TeamResponse response = new TeamResponse();
            response.setName("诗词小队");
            when(teamService.createTeam(1L, "诗词小队")).thenReturn(response);

            Result<TeamResponse> result = teamController.createTeam("诗词小队");

            assertEquals(200, result.getCode());
            assertEquals("诗词小队", result.getData().getName());
        }
    }

    @Test
    void joinTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).joinTeam(1L, 1L, "ABCD1234");

            Result<Void> result = teamController.joinTeam(1L, "ABCD1234");

            assertEquals(200, result.getCode());
            verify(teamService).joinTeam(1L, 1L, "ABCD1234");
        }
    }

    @Test
    void leaveTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).leaveTeam(1L);

            Result<Void> result = teamController.leaveTeam();

            assertEquals(200, result.getCode());
            verify(teamService).leaveTeam(1L);
        }
    }

    @Test
    void getMyTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            TeamResponse response = new TeamResponse();
            response.setName("诗词小队");
            when(teamService.getMyTeam(1L)).thenReturn(response);

            Result<TeamResponse> result = teamController.getMyTeam();

            assertEquals(200, result.getCode());
            assertEquals("诗词小队", result.getData().getName());
        }
    }

    @Test
    void getTeamDetail_returnsSuccess() {
        TeamResponse response = new TeamResponse();
        response.setName("诗词小队");
        when(teamService.getTeamDetail(1L)).thenReturn(response);

        Result<TeamResponse> result = teamController.getTeamDetail(1L);

        assertEquals(200, result.getCode());
        assertEquals("诗词小队", result.getData().getName());
    }

    @Test
    void updateTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).updateTeam(1L, 1L, "新名字");

            Result<Void> result = teamController.updateTeam(1L, "新名字");

            assertEquals(200, result.getCode());
            verify(teamService).updateTeam(1L, 1L, "新名字");
        }
    }

    @Test
    void removeMember_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).removeMember(1L, 1L, 2L);

            Result<Void> result = teamController.removeMember(1L, 2L);

            assertEquals(200, result.getCode());
            verify(teamService).removeMember(1L, 1L, 2L);
        }
    }

    @Test
    void transferLeadership_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).transferLeadership(1L, 1L, 2L);

            Result<Void> result = teamController.transferLeadership(1L, 2L);

            assertEquals(200, result.getCode());
            verify(teamService).transferLeadership(1L, 1L, 2L);
        }
    }

    @Test
    void dissolveTeam_returnsSuccess() {
        try (MockedStatic<SecurityUtil> mocked = mockStatic(SecurityUtil.class)) {
            mocked.when(SecurityUtil::getCurrentUserIdOrThrow).thenReturn(1L);
            doNothing().when(teamService).dissolveTeam(1L, 1L);

            Result<Void> result = teamController.dissolveTeam(1L);

            assertEquals(200, result.getCode());
            verify(teamService).dissolveTeam(1L, 1L);
        }
    }

    @Test
    void getTeamRankings_returnsSuccess() {
        IPage<TeamResponse> page = new Page<>();
        page.setTotal(1);
        page.setRecords(List.of(new TeamResponse()));
        when(teamService.getTeamRankings(1, 10)).thenReturn(page);

        Result<IPage<TeamResponse>> result = teamController.getTeamRankings(1, 10);

        assertEquals(200, result.getCode());
        assertEquals(1L, result.getData().getTotal());
    }
}
