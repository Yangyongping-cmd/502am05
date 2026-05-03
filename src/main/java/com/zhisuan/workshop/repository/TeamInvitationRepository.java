package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.TeamInvitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamInvitationRepository extends JpaRepository<TeamInvitation, Long> {

    List<TeamInvitation> findByTeam(Team team);

    List<TeamInvitation> findByEmailAndStatus(String email, TeamInvitation.InvitationStatus status);

    List<TeamInvitation> findByTeamAndStatus(Team team, TeamInvitation.InvitationStatus status);
}
