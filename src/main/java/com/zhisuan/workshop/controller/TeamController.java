package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.TeamInvitation;
import com.zhisuan.workshop.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/teams")
public class TeamController {

    @Autowired
    private TeamService teamService;

    @GetMapping("/{id}")
    public ResponseEntity<Team> getTeam(@PathVariable Long id) {
        Optional<Team> teamOpt = teamService.getTeamById(id);
        return teamOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Team>> searchTeams(@RequestParam String keyword) {
        List<Team> teams = teamService.searchTeams(keyword);
        return ResponseEntity.ok(teams);
    }

    @PostMapping
    public ResponseEntity<Team> createTeam(@RequestBody Map<String, Object> request) {
        Team team = new Team();
        team.setName((String) request.get("name"));
        team.setDescription((String) request.get("description"));
        
        Long founderId = ((Number) request.get("founderId")).longValue();
        com.zhisuan.workshop.entity.User founder = new com.zhisuan.workshop.entity.User();
        founder.setId(founderId);
        
        Team created = teamService.createTeam(team, founder);
        return ResponseEntity.ok(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Team> updateTeam(@PathVariable Long id, @RequestBody Team team) {
        Optional<Team> existingOpt = teamService.getTeamById(id);
        if (existingOpt.isPresent()) {
            Team existing = existingOpt.get();
            existing.setName(team.getName());
            existing.setDescription(team.getDescription());
            existing.setAvatar(team.getAvatar());
            return ResponseEntity.ok(teamService.updateTeam(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        teamService.deleteTeam(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{teamId}/members")
    public ResponseEntity<Team> addMember(@PathVariable Long teamId, @RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        Team updated = teamService.addMember(teamId, user);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{teamId}/members/{userId}")
    public ResponseEntity<Team> removeMember(@PathVariable Long teamId, @PathVariable Long userId) {
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        Team updated = teamService.removeMember(teamId, user);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{teamId}/invitations")
    public ResponseEntity<TeamInvitation> sendInvitation(@PathVariable Long teamId, @RequestBody Map<String, Object> request) {
        String email = (String) request.get("email");
        Long inviterId = ((Number) request.get("inviterId")).longValue();
        
        com.zhisuan.workshop.entity.User inviter = new com.zhisuan.workshop.entity.User();
        inviter.setId(inviterId);
        
        TeamInvitation invitation = teamService.sendInvitation(teamId, email, inviter);
        if (invitation != null) {
            return ResponseEntity.ok(invitation);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/invitations")
    public ResponseEntity<List<TeamInvitation>> getInvitations(@RequestParam String email) {
        List<TeamInvitation> invitations = teamService.getInvitationsByEmail(email);
        return ResponseEntity.ok(invitations);
    }

    @PostMapping("/invitations/{id}/accept")
    public ResponseEntity<TeamInvitation> acceptInvitation(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        Long userId = ((Number) request.get("userId")).longValue();
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        TeamInvitation invitation = teamService.acceptInvitation(id, user);
        if (invitation != null) {
            return ResponseEntity.ok(invitation);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/invitations/{id}/reject")
    public ResponseEntity<TeamInvitation> rejectInvitation(@PathVariable Long id) {
        TeamInvitation invitation = teamService.rejectInvitation(id);
        if (invitation != null) {
            return ResponseEntity.ok(invitation);
        }
        return ResponseEntity.notFound().build();
    }
}
