package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.entity.Team;
import com.zhisuan.workshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TeamRepository extends JpaRepository<Team, Long> {

    List<Team> findByFounder(User founder);

    List<Team> findByMembersContaining(User member);

    List<Team> findByNameContainingIgnoreCase(String name);
}
