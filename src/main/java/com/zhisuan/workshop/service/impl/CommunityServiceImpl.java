package com.zhisuan.workshop.service.impl;

import com.zhisuan.workshop.entity.Comment;
import com.zhisuan.workshop.entity.Post;
import com.zhisuan.workshop.entity.User;
import com.zhisuan.workshop.repository.CommentRepository;
import com.zhisuan.workshop.repository.PostRepository;
import com.zhisuan.workshop.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class CommunityServiceImpl implements CommunityService {

    @Autowired
    private PostRepository postRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Override
    @Transactional
    public Post createPost(Post post, User author) {
        post.setAuthor(author);
        post.setLikeCount(0);
        post.setViewCount(0);
        return postRepository.save(post);
    }

    @Override
    public Optional<Post> getPostById(Long id) {
        return postRepository.findById(id);
    }

    @Override
    public List<Post> getAllPosts() {
        return postRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    public List<Post> getPostsByAuthor(User author) {
        return postRepository.findByAuthor(author);
    }

    @Override
    public List<Post> getPostsByCategory(String category) {
        return postRepository.findByCategory(category);
    }

    @Override
    public List<Post> searchPosts(String keyword) {
        return postRepository.findByTitleContainingIgnoreCase(keyword);
    }

    @Override
    public List<Post> getPopularPosts() {
        return postRepository.findAllByOrderByLikeCountDesc();
    }

    @Override
    @Transactional
    public Post updatePost(Post post) {
        return postRepository.save(post);
    }

    @Override
    @Transactional
    public void deletePost(Long id) {
        postRepository.deleteById(id);
    }

    @Override
    @Transactional
    public Post incrementLike(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            post.setLikeCount(post.getLikeCount() + 1);
            return postRepository.save(post);
        }
        return null;
    }

    @Override
    @Transactional
    public Post incrementView(Long postId) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            post.setViewCount(post.getViewCount() + 1);
            return postRepository.save(post);
        }
        return null;
    }

    @Override
    @Transactional
    public Comment addComment(Long postId, Comment comment, User author) {
        Optional<Post> postOpt = postRepository.findById(postId);
        if (postOpt.isPresent()) {
            Post post = postOpt.get();
            comment.setPost(post);
            comment.setAuthor(author);
            return commentRepository.save(comment);
        }
        return null;
    }

    @Override
    public Optional<Comment> getCommentById(Long id) {
        return commentRepository.findById(id);
    }

    @Override
    public List<Comment> getCommentsByPost(Long postId) {
        Post post = new Post();
        post.setId(postId);
        return commentRepository.findByPostOrderByCreatedAtDesc(post);
    }

    @Override
    @Transactional
    public Comment replyToComment(Long parentCommentId, Comment reply, User author) {
        Optional<Comment> parentOpt = commentRepository.findById(parentCommentId);
        if (parentOpt.isPresent()) {
            Comment parent = parentOpt.get();
            reply.setPost(parent.getPost());
            reply.setAuthor(author);
            reply.setParentComment(parent);
            return commentRepository.save(reply);
        }
        return null;
    }

    @Override
    @Transactional
    public void deleteComment(Long id) {
        commentRepository.deleteById(id);
    }
}
