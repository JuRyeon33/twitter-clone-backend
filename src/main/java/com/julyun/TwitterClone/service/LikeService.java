package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.entity.Like;
import com.julyun.TwitterClone.entity.Post;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.exception.ResourceNotFoundException;
import com.julyun.TwitterClone.repository.LikeRepository;
import com.julyun.TwitterClone.repository.PostRepository;
import com.julyun.TwitterClone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class LikeService {
    private final LikeRepository likeRepository;
    private final PostRepository postRepository;
    private final UserRepository userRepository;

    public boolean toggleLike(Long postId, String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found"));

        Optional<Like> existingLike = likeRepository.findByUserAndPost(user, post);

        if (existingLike.isPresent()) {
            likeRepository.delete(existingLike.get());
            return false; // 좋아요 취소
        } else {
            Like like = new Like();
            like.setUser(user);
            like.setPost(post);
            likeRepository.save(like);
            return true; // 좋아요 추가
        }
    }
}
