package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.entity.Mentor;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.service.MentorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/mentors")
public class MentorController {

    @Autowired
    private MentorService mentorService;

    @PostMapping("/register")
    public ResponseEntity<Mentor> registerAsMentor(
            @RequestBody Mentor mentor,
            @RequestParam Long userId) {
        com.zhisuan.workshop.entity.User user = new com.zhisuan.workshop.entity.User();
        user.setId(userId);
        
        Mentor registered = mentorService.registerAsMentor(mentor, user);
        return ResponseEntity.ok(registered);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Mentor> getMentorById(@PathVariable Long id) {
        Optional<Mentor> mentorOpt = mentorService.getMentorById(id);
        return mentorOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/active")
    public ResponseEntity<List<Mentor>> getAllActiveMentors() {
        List<Mentor> mentors = mentorService.getAllActiveMentors();
        return ResponseEntity.ok(mentors);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Mentor>> getMentorsByExpertise(@RequestParam String expertise) {
        List<Mentor> mentors = mentorService.getMentorsByExpertise(expertise);
        return ResponseEntity.ok(mentors);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Mentor> updateMentorProfile(@PathVariable Long id, @RequestBody Mentor mentor) {
        Optional<Mentor> existingOpt = mentorService.getMentorById(id);
        if (existingOpt.isPresent()) {
            Mentor existing = existingOpt.get();
            existing.setExpertiseFields(mentor.getExpertiseFields());
            existing.setWorkExperience(mentor.getWorkExperience());
            existing.setAchievements(mentor.getAchievements());
            return ResponseEntity.ok(mentorService.updateMentorProfile(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/approve")
    public ResponseEntity<Mentor> approveMentor(@PathVariable Long id) {
        Mentor mentor = mentorService.approveMentor(id);
        if (mentor != null) {
            return ResponseEntity.ok(mentor);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/suspend")
    public ResponseEntity<Mentor> suspendMentor(@PathVariable Long id) {
        Mentor mentor = mentorService.suspendMentor(id);
        if (mentor != null) {
            return ResponseEntity.ok(mentor);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{mentorId}/assign-project/{projectId}")
    public ResponseEntity<Project> assignMentorToProject(
            @PathVariable Long mentorId,
            @PathVariable Long projectId) {
        Project project = mentorService.assignMentorToProject(mentorId, projectId);
        if (project != null) {
            return ResponseEntity.ok(project);
        }
        return ResponseEntity.notFound().build();
    }

    @PutMapping("/{id}/rating")
    public ResponseEntity<Mentor> updateRating(
            @PathVariable Long id,
            @RequestBody Map<String, Double> request) {
        double rating = request.get("rating");
        Mentor mentor = mentorService.updateRating(id, rating);
        if (mentor != null) {
            return ResponseEntity.ok(mentor);
        }
        return ResponseEntity.notFound().build();
    }
}
