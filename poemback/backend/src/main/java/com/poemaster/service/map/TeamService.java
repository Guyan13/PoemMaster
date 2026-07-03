package com.poemaster.service.map;

import com.poemaster.dto.map.TeamResponse;
import com.baomidou.mybatisplus.core.metadata.IPage;



public interface TeamService {

    TeamResponse createTeam(Long userId, String name);

    void joinTeam(Long userId, Long teamId, String inviteCode);

    void joinByInviteCode(Long userId, String inviteCode);

    void leaveTeam(Long userId);

    TeamResponse getMyTeam(Long userId);

    TeamResponse getTeamDetail(Long teamId);

    void updateTeam(Long userId, Long teamId, String name);

    void removeMember(Long leaderId, Long teamId, Long memberUserId);

    void transferLeadership(Long leaderId, Long teamId, Long newLeaderId);

    void dissolveTeam(Long leaderId, Long teamId);

    IPage<TeamResponse> getTeamRankings(long page, long size);

    void inviteMember(Long leaderId, Long teamId, Long userId);
}
