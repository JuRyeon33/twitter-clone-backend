package com.julyun.TwitterClone.service;

import com.julyun.TwitterClone.dto.AuthRequest;
import com.julyun.TwitterClone.dto.AuthResponse;
import com.julyun.TwitterClone.dto.RegisterRequest;
import com.julyun.TwitterClone.dto.UserResponse;
import com.julyun.TwitterClone.entity.User;
import com.julyun.TwitterClone.repository.UserRepository;
import com.julyun.TwitterClone.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    public AuthResponse register(RegisterRequest request) {
        var user = new User();
        user.setFullName(request.getFullName());
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        userRepository.save(user);

        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .user(UserResponse.from(user))
                .build();
    }

    public AuthResponse login(AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );
        // 위에서 인증이 실패하면 예외가 발생하므로, 아래 코드는 인증 성공 시에만 실행됨.
        // 이메일로 유저를 찾도록 UserDetailsService를 수정해야 할 수 있음. 여기서는 username으로 찾고 있다고 가정.
        var user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(); // User not found exception
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        return AuthResponse.builder()
                .accessToken(jwtToken)
                .refreshToken(refreshToken)
                .user(UserResponse.from(user))
                .build();
    }
}
