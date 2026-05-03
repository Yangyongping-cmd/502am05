package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.TeamInvitation;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.repository.TeamInvitationRepository;
import com.zhisuan.workshop.repository.TeamRepository;
import com.zhisuan.workshop.repository.UserRepository;
import com.zhisuan.workshop.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class TeamServiceImpl implements TeamService {

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private TeamInvitationRepository invitationRepository;

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional
    public Team createTeam(Team team, User founder) {
        team.setFounder(founder);
        team.getMembers().add(founder);
        return teamRepository.save(team);
    }

    @Override
    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }

    @Override
    public List<Team> getTeamsByUser(User user) {
        return teamRepository.findByMembersContaining(user);
    }

    @Override
    public List<Team> searchTeams(String keyword) {
        return teamRepository.findByNameContainingIgnoreCase(keyword);
    }

    @Override
    @Transactional
    public Team updateTeam(Team team) {
        return teamRepository.save(team);
    }

    @Override
    @Transactional
    public void deleteTeam(Long id) {
        teamRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Team addMember(Long teamId, User user) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            team.getMembers().add(user);
            return teamRepository.save(team);
        }
        return null;
    }

    @Override
    @Transactional
    public Team removeMember(Long teamId, User user) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            if (team.getFounder().getId().equals(user.getId())) {
                return null;
            }
            team.getMembers().remove(user);
            return teamRepository.save(team);
        }
        return null;
    }

    @Override
    @Transactional
    public TeamInvitation sendInvitation(Long teamId, String email, User inviter) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            TeamInvitation invitation = new TeamInvitation();
            invitation.setTeam(teamOpt.get());
            invitation.setEmail(email);
            invitation.setInviter(inviter);
            invitation.setStatus(TeamInvitation.InvitationStatus.PENDING);
            return invitationRepository.save(invitation);
        }
        return null;
    }

    @Override
    public Optional<TeamInvitation> getInvitationById(Long id) {
        return invitationRepository.findById(id);
    }

    @Override
    public List<TeamInvitation> getInvitationsByEmail(String email) {
        return invitationRepository.findByEmailAndStatus(email, TeamInvitation.InvitationStatus.PENDING);
    }

    @Override
    @Transactional
    public TeamInvitation acceptInvitation(Long invitationId, User user) {
        Optional<TeamInvitation> invitationOpt = invitationRepository.findById(invitationId);
        if (invitationOpt.isPresent()) {
            TeamInvitation invitation = invitationOpt.get();
            if (!invitation.getStatus().equals(TeamInvitation.InvitationStatus.PENDING)) {
                return null;
            }
            if (!user.getEmail().equals(invitation.getEmail())) {
                return null;
            }
            invitation.setStatus(TeamInvitation.InvitationStatus.ACCEPTED);
            Team team = invitation.getTeam();
            team.getMembers().add(user);
            teamRepository.save(team);
            return invitationRepository.save(invitation);
        }
        return null;
    }

    @Override
    @Transactional
    public TeamInvitation rejectInvitation(Long invitationId) {
        Optional<TeamInvitation> invitationOpt = invitationRepository.findById(invitationId);
        if (invitationOpt.isPresent()) {
            TeamInvitation invitation = invitationOpt.get();
            if (!invitation.getStatus().equals(TeamInvitation.InvitationStatus.PENDING)) {
                return null;
            }
            invitation.setStatus(TeamInvitation.InvitationStatus.REJECTED);
            return invitationRepository.save(invitation);
        }
        return null;
    }

    @Override
    public boolean isTeamMember(Long teamId, User user) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        return teamOpt.map(team -> team.getMembers().contains(user)).orElse(false);
    }

    @Override
    public boolean isTeamFounder(Long teamId, User user) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        return teamOpt.map(team -> team.getFounder().getId().equals(user.getId())).orElse(false);
    }
}
