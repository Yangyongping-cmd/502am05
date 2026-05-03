package com.zhisuan.workshop.entity;

import com.zhisuan.workshop.common.enums.MentorStatus;

import javax.persistence.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "mentors")
public class Mentor extends BaseEntity {

    @Column(name = "expertise_fields")
    private String expertiseFields;

    @Column(name = "work_experience")
    private String workExperience;

    private String achievements;

    @Column(name = "rating_score")
    private double ratingScore = 5.0;

    @Column(name = "mentored_count")
    private int mentoredCount = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MentorStatus status = MentorStatus.PENDING;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @OneToMany(mappedBy = "assignedMentor")
    private Set<Project> projects = new HashSet<>();

    public String getExpertiseFields() {
        return expertiseFields;
    }

    public void setExpertiseFields(String expertiseFields) {
        this.expertiseFields = expertiseFields;
    }

    public String getWorkExperience() {
        return workExperience;
    }

    public void setWorkExperience(String workExperience) {
        this.workExperience = workExperience;
    }

    public String getAchievements() {
        return achievements;
    }

    public void setAchievements(String achievements) {
        this.achievements = achievements;
    }

    public double getRatingScore() {
        return ratingScore;
    }

    public void setRatingScore(double ratingScore) {
        this.ratingScore = ratingScore;
    }

    public int getMentoredCount() {
        return mentoredCount;
    }

    public void setMentoredCount(int mentoredCount) {
        this.mentoredCount = mentoredCount;
    }

    public MentorStatus getStatus() {
        return status;
    }

    public void setStatus(MentorStatus status) {
        this.status = status;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<Project> getProjects() {
        return projects;
    }

    public void setProjects(Set<Project> projects) {
        this.projects = projects;
    }
}
