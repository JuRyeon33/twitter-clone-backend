package com.julyun.TwitterClone.controller;

import com.julyun.TwitterClone.exception.UnauthorizedException;
import com.julyun.TwitterClone.service.LikeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/posts/{postId}/like")
@RequiredArgsConstructor
public class LikeController {

    private final LikeService likeService;

    @PostMapping
    public ResponseEntity<Map<String, Boolean>> toggleLike(
            @PathVariable Long postId,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Login required.");
        }
        String username = ((UserDetails) authentication.getPrincipal()).getUsername();
        boolean liked = likeService.toggleLike(postId, username);
        return ResponseEntity.ok(Map.of("liked", liked));
    }
}
