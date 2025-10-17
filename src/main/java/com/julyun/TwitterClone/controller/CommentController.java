package com.julyun.TwitterClone.controller;

import com.julyun.TwitterClone.dto.CommentRequest;
import com.julyun.TwitterClone.dto.CommentResponse;
import com.julyun.TwitterClone.exception.UnauthorizedException;
import com.julyun.TwitterClone.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @PostMapping
    public ResponseEntity<CommentResponse> createComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentRequest request,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Login required.");
        }
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        CommentResponse createdComment = commentService.createComment(postId, request, username);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdComment);
    }

    @GetMapping
    public ResponseEntity<List<CommentResponse>> getComments(@PathVariable Long postId) {
        List<CommentResponse> comments = commentService.getCommentsForPost(postId);
        return ResponseEntity.ok(comments);
    }

    @DeleteMapping("/{commentId}")
    public ResponseEntity<Void> deleteComment(
            @PathVariable Long postId, // 경로 일관성을 위해 postId도 받지만, 실제 로직에서는 commentId만 사용
            @PathVariable Long commentId,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Login required.");
        }
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        commentService.deleteComment(commentId, username);
        return ResponseEntity.noContent().build();
    }
}
