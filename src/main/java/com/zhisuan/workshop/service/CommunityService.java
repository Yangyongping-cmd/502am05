package com.zhisuan.workshop.service;

import com.zhisuan.workshop.entity.Comment;
import com.zhisuan.workshop.entity.Post;
import com.zhisuan.workshop.entity.User;

import java.util.List;
import java.util.Optional;

public interface CommunityService {

    Post createPost(Post post, User author);

    Optional<Post> getPostById(Long id);

    List<Post> getAllPosts();

    List<Post> getPostsByAuthor(User author);

    List<Post> getPostsByCategory(String category);

    List<Post> searchPosts(String keyword);

    List<Post> getPopularPosts();

    Post updatePost(Post post);

    void deletePost(Long id);

    Post incrementLike(Long postId);

    Post incrementView(Long postId);

    Comment addComment(Long postId, Comment comment, User author);

    Optional<Comment> getCommentById(Long id);

    List<Comment> getCommentsByPost(Long postId);

    Comment replyToComment(Long parentCommentId, Comment reply, User author);

    void deleteComment(Long id);
}
