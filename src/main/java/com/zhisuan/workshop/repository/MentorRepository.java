package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.common.enums.MentorStatus;
import com.zhisuan.workshop.entity.Mentor;
import com.zhisuan.workshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MentorRepository extends JpaRepository<Mentor, Long> {

    Optional<Mentor> findByUser(User user);

    List<Mentor> findByStatus(MentorStatus status);

    List<Mentor> findByExpertiseFieldsContaining(String expertise);

    List<Mentor> findByStatusOrderByRatingScoreDesc(MentorStatus status);
}
