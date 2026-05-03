package com.zhisuan.workshop.repository;

import com.zhisuan.workshop.entity.Post;
import com.zhisuan.workshop.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {

    List<Post> findByAuthor(User author);

    List<Post> findByCategory(String category);

    List<Post> findByTitleContainingIgnoreCase(String keyword);

    List<Post> findByTagsContaining(String tag);

    List<Post> findAllByOrderByCreatedAtDesc();

    List<Post> findAllByOrderByLikeCountDesc();
}
