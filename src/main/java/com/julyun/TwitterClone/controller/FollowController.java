package com.julyun.TwitterClone.controller;

import com.julyun.TwitterClone.dto.UserResponse;
import com.julyun.TwitterClone.exception.UnauthorizedException;
import com.julyun.TwitterClone.service.FollowService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users/{userId}")
@RequiredArgsConstructor
public class FollowController {

    private final FollowService followService;

    @PostMapping("/follow")
    public ResponseEntity<Map<String, Boolean>> toggleFollow(
            @PathVariable Long userId,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new UnauthorizedException("Login required.");
        }
        String currentUsername = ((UserDetails) authentication.getPrincipal()).getUsername();
        boolean followed = followService.toggleFollow(userId, currentUsername);
        return ResponseEntity.ok(Map.of("followed", followed));
    }

    @GetMapping("/followers")
    public ResponseEntity<List<UserResponse>> getFollowers(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowers(userId));
    }

    @GetMapping("/following")
    public ResponseEntity<List<UserResponse>> getFollowing(@PathVariable Long userId) {
        return ResponseEntity.ok(followService.getFollowing(userId));
    }
}
