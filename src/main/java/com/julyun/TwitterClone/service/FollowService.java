package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.dto.UserResponse;
import com.julyun.TwitterClone.entity.Follow;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.exception.BadRequestException;
import com.julyun.TwitterClone.exception.ResourceNotFoundException;
import com.julyun.TwitterClone.repository.FollowRepository;
import com.julyun.TwitterClone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FollowService {
    private final FollowRepository followRepository;
    private final UserRepository userRepository;

    public boolean toggleFollow(Long targetUserId, String currentUsername) {
        User currentUser = userRepository.findByUsername(currentUsername)
                .orElseThrow(() -> new ResourceNotFoundException("Current user not found"));

        User targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ResourceNotFoundException("Target user not found"));

        if (currentUser.getId().equals(targetUser.getId())) {
            throw new BadRequestException("You cannot follow yourself");
        }

        Optional<Follow> existingFollow = followRepository.findByFollowerAndFollowing(currentUser, targetUser);

        if (existingFollow.isPresent()) {
            followRepository.delete(existingFollow.get());
            return false; // 언팔로우
        } else {
            Follow follow = new Follow();
            follow.setFollower(currentUser);
            follow.setFollowing(targetUser);
            followRepository.save(follow);
            return true; // 팔로우
        }
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowers(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return followRepository.findByFollowing(user).stream()
                .map(follow -> UserResponse.from(follow.getFollower()))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<UserResponse> getFollowing(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return followRepository.findByFollower(user).stream()
                .map(follow -> UserResponse.from(follow.getFollowing()))
                .collect(Collectors.toList());
    }
}
