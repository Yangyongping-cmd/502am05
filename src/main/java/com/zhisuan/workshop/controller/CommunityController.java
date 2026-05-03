package com.zhisuan.workshop.controller;

import com.zhisuan.workshop.entity.Comment;
import com.zhisuan.workshop.entity.Post;
import com.zhisuan.workshop.service.CommunityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/community")
public class CommunityController {

    @Autowired
    private CommunityService communityService;

    @PostMapping("/posts")
    public ResponseEntity<Post> createPost(
            @RequestBody Post post,
            @RequestParam Long authorId) {
        com.zhisuan.workshop.entity.User author = new com.zhisuan.workshop.entity.User();
        author.setId(authorId);
        
        Post created = communityService.createPost(post, author);
        return ResponseEntity.ok(created);
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<Post> getPostById(@PathVariable Long id) {
        Optional<Post> postOpt = communityService.getPostById(id);
        if (postOpt.isPresent()) {
            communityService.incrementView(id);
            return ResponseEntity.ok(postOpt.get());
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/posts")
    public ResponseEntity<List<Post>> getAllPosts() {
        List<Post> posts = communityService.getAllPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/posts/popular")
    public ResponseEntity<List<Post>> getPopularPosts() {
        List<Post> posts = communityService.getPopularPosts();
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/posts/search")
    public ResponseEntity<List<Post>> searchPosts(@RequestParam String keyword) {
        List<Post> posts = communityService.searchPosts(keyword);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/posts/category/{category}")
    public ResponseEntity<List<Post>> getPostsByCategory(@PathVariable String category) {
        List<Post> posts = communityService.getPostsByCategory(category);
        return ResponseEntity.ok(posts);
    }

    @PutMapping("/posts/{id}")
    public ResponseEntity<Post> updatePost(@PathVariable Long id, @RequestBody Post post) {
        Optional<Post> existingOpt = communityService.getPostById(id);
        if (existingOpt.isPresent()) {
            Post existing = existingOpt.get();
            existing.setTitle(post.getTitle());
            existing.setContent(post.getContent());
            existing.setTags(post.getTags());
            existing.setCategory(post.getCategory());
            return ResponseEntity.ok(communityService.updatePost(existing));
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/posts/{id}")
    public ResponseEntity<Void> deletePost(@PathVariable Long id) {
        communityService.deletePost(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/posts/{id}/like")
    public ResponseEntity<Post> likePost(@PathVariable Long id) {
        Post post = communityService.incrementLike(id);
        if (post != null) {
            return ResponseEntity.ok(post);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/posts/{postId}/comments")
    public ResponseEntity<Comment> addComment(
            @PathVariable Long postId,
            @RequestBody Comment comment,
            @RequestParam Long authorId) {
        com.zhisuan.workshop.entity.User author = new com.zhisuan.workshop.entity.User();
        author.setId(authorId);
        
        Comment created = communityService.addComment(postId, comment, author);
        if (created != null) {
            return ResponseEntity.ok(created);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/posts/{postId}/comments")
    public ResponseEntity<List<Comment>> getCommentsByPost(@PathVariable Long postId) {
        List<Comment> comments = communityService.getCommentsByPost(postId);
        return ResponseEntity.ok(comments);
    }

    @PostMapping("/comments/{parentId}/reply")
    public ResponseEntity<Comment> replyToComment(
            @PathVariable Long parentId,
            @RequestBody Comment reply,
            @RequestParam Long authorId) {
        com.zhisuan.workshop.entity.User author = new com.zhisuan.workshop.entity.User();
        author.setId(authorId);
        
        Comment created = communityService.replyToComment(parentId, reply, author);
        if (created != null) {
            return ResponseEntity.ok(created);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("/comments/{id}")
    public ResponseEntity<Void> deleteComment(@PathVariable Long id) {
        communityService.deleteComment(id);
        return ResponseEntity.noContent().build();
    }
}
