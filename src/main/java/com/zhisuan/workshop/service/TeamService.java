package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.TeamInvitation;
import com.zhisuan.workshop.entity.User;

import java.util.List;
import java.util.Optional;

public interface TeamService {

    Team createTeam(Team team, User founder);

    Optional<Team> getTeamById(Long id);

    List<Team> getTeamsByUser(User user);

    List<Team> searchTeams(String keyword);

    Team updateTeam(Team team);

    void deleteTeam(Long id);

    Team addMember(Long teamId, User user);

    Team removeMember(Long teamId, User user);

    TeamInvitation sendInvitation(Long teamId, String email, User inviter);

    Optional<TeamInvitation> getInvitationById(Long id);

    List<TeamInvitation> getInvitationsByEmail(String email);

    TeamInvitation acceptInvitation(Long invitationId, User user);

    TeamInvitation rejectInvitation(Long invitationId);

    boolean isTeamMember(Long teamId, User user);

    boolean isTeamFounder(Long teamId, User user);
}
