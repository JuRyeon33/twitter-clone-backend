package com.julyun.TwitterClone.controller;

import com.julyun.TwitterClone.dto.PostRequest;
import com.julyun.TwitterClone.dto.PostResponse;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

    private final PostService postService;

    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @RequestBody PostRequest request,
            Authentication authentication
    ) {
        // 인증 정보에서 User 객체를 직접 가져옵니다.
        User currentUser = (User) authentication.getPrincipal();
        // 서비스에 사용자 이름 대신 User 객체를 전달합니다.
        PostResponse post = postService.createPost(request, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(post);
    }

    @GetMapping
    public ResponseEntity<Page<PostResponse>> getPosts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<PostResponse> posts = postService.getPosts(pageable);
        return ResponseEntity.ok(posts);
    }

    @GetMapping("/{postId}")
    public ResponseEntity<PostResponse> getPost(@PathVariable Long postId) {
        PostResponse post = postService.getPost(postId);
        return ResponseEntity.ok(post);
    }

    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> deletePost(@PathVariable Long postId, Authentication authentication) {
        User currentUser = (User) authentication.getPrincipal();
        postService.deletePost(postId, currentUser);
        return ResponseEntity.noContent().build();
    }
}

