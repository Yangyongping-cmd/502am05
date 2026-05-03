package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Mentor;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.User;

import java.util.List;
import java.util.Optional;

public interface MentorService {

    Mentor registerAsMentor(Mentor mentor, User user);

    Optional<Mentor> getMentorById(Long id);

    Optional<Mentor> getMentorByUser(User user);

    List<Mentor> getAllActiveMentors();

    List<Mentor> getMentorsByExpertise(String expertise);

    Mentor updateMentorProfile(Mentor mentor);

    Mentor approveMentor(Long mentorId);

    Mentor suspendMentor(Long mentorId);

    Project assignMentorToProject(Long mentorId, Long projectId);

    Mentor updateRating(Long mentorId, double rating);
}
