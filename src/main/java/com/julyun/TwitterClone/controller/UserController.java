package com.julyun.TwitterClone.controller;

import com.julyun.TwitterClone.dto.UserResponse;
import com.julyun.TwitterClone.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 사용자 프로필 조회 API
     * GET /api/users/{username}
     */
    @GetMapping("/{username}")
    public ResponseEntity<UserResponse> getUserProfile(@PathVariable String username) {
        UserResponse userProfile = userService.getUserProfile(username);
        return ResponseEntity.ok(userProfile);
    }
}
