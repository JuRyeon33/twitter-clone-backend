package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.dto.UserResponse;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.exception.ResourceNotFoundException;
import com.julyun.TwitterClone.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    /**
     * 사용자 이름으로 프로필 정보 조회
     * @param username 조회할 사용자 이름
     * @return 사용자 정보 DTO
     */
    public UserResponse getUserProfile(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with username: " + username));

        // TODO: 팔로워 수, 팔로잉 수, 게시물 목록 등 추가 정보 가공

        return UserResponse.from(user);
    }
}
