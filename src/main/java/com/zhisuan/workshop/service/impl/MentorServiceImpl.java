package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.common.enums.MentorStatus;
import com.zhisuan.workshop.entity.Mentor;
import com.zhisuan.workshop.entity.Project;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.repository.MentorRepository;
import com.zhisuan.workshop.repository.ProjectRepository;
import com.zhisuan.workshop.service.MentorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class MentorServiceImpl implements MentorService {

    @Autowired
    private MentorRepository mentorRepository;

    @Autowired
    private ProjectRepository projectRepository;

    @Override
    @Transactional
    public Mentor registerAsMentor(Mentor mentor, User user) {
        mentor.setUser(user);
        mentor.setStatus(MentorStatus.PENDING);
        mentor.setRatingScore(5.0);
        mentor.setMentoredCount(0);
        return mentorRepository.save(mentor);
    }

    @Override
    public Optional<Mentor> getMentorById(Long id) {
        return mentorRepository.findById(id);
    }

    @Override
    public Optional<Mentor> getMentorByUser(User user) {
        return mentorRepository.findByUser(user);
    }

    @Override
    public List<Mentor> getAllActiveMentors() {
        return mentorRepository.findByStatusOrderByRatingScoreDesc(MentorStatus.ACTIVE);
    }

    @Override
    public List<Mentor> getMentorsByExpertise(String expertise) {
        return mentorRepository.findByExpertiseFieldsContaining(expertise);
    }

    @Override
    @Transactional
    public Mentor updateMentorProfile(Mentor mentor) {
        return mentorRepository.save(mentor);
    }

    @Override
    @Transactional
    public Mentor approveMentor(Long mentorId) {
        Optional<Mentor> mentorOpt = mentorRepository.findById(mentorId);
        if (mentorOpt.isPresent()) {
            Mentor mentor = mentorOpt.get();
            mentor.setStatus(MentorStatus.ACTIVE);
            return mentorRepository.save(mentor);
        }
        return null;
    }

    @Override
    @Transactional
    public Mentor suspendMentor(Long mentorId) {
        Optional<Mentor> mentorOpt = mentorRepository.findById(mentorId);
        if (mentorOpt.isPresent()) {
            Mentor mentor = mentorOpt.get();
            mentor.setStatus(MentorStatus.SUSPENDED);
            return mentorRepository.save(mentor);
        }
        return null;
    }

    @Override
    @Transactional
    public Project assignMentorToProject(Long mentorId, Long projectId) {
        Optional<Mentor> mentorOpt = mentorRepository.findById(mentorId);
        Optional<Project> projectOpt = projectRepository.findById(projectId);
        
        if (mentorOpt.isPresent() && projectOpt.isPresent()) {
            Mentor mentor = mentorOpt.get();
            Project project = projectOpt.get();
            
            project.setAssignedMentor(mentor);
            mentor.setMentoredCount(mentor.getMentoredCount() + 1);
            
            mentorRepository.save(mentor);
            return projectRepository.save(project);
        }
        return null;
    }

    @Override
    @Transactional
    public Mentor updateRating(Long mentorId, double rating) {
        Optional<Mentor> mentorOpt = mentorRepository.findById(mentorId);
        if (mentorOpt.isPresent()) {
            Mentor mentor = mentorOpt.get();
            double currentRating = mentor.getRatingScore();
            int mentoredCount = mentor.getMentoredCount();
            
            double newRating = (currentRating * mentoredCount + rating) / (mentoredCount + 1);
            mentor.setRatingScore(Math.min(5.0, Math.max(1.0, newRating)));
            
            return mentorRepository.save(mentor);
        }
        return null;
    }
}
