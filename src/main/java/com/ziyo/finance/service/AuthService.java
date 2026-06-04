package com.ziyo.finance.service;

import com.ziyo.finance.dto.request.LoginRequest;
import com.ziyo.finance.dto.response.LoginResponse;
import com.ziyo.finance.dto.request.RegisterRequest;
import com.ziyo.finance.dto.response.UserResponse;
import com.ziyo.finance.entity.User;
import com.ziyo.finance.exception.BadRequestException;
import com.ziyo.finance.repository.UserRepository;
import com.ziyo.finance.security.CustomUserDetailsService;
import com.ziyo.finance.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    public UserResponse register(RegisterRequest request){
        if (userRepository.existsByEmail(request.email())) {
            throw new BadRequestException("Email already exists");
        }
        User user=User.builder()
                .fullName(request.fullName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .build();
        User savedUser =userRepository.save(user);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getRole(),
                savedUser.getCreatedAt()
        );
    }

    public LoginResponse login(LoginRequest request){
        User user=userRepository.findByEmail(request.email())
                .orElseThrow(()-> new BadRequestException("Invalid email or password"));
        boolean passwordMatches=passwordEncoder.matches(
                request.password(),
                user.getPassword()
        );
        if (!passwordMatches){
            throw new BadRequestException("Invalid email or password");
        }
        UserDetails userDetails = userDetailsService.loadUserByUsername(user.getEmail());
        String token = jwtService.generateToken(userDetails);

        return new LoginResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole(),
                token,
                "Login successful"
        );
    }
}
