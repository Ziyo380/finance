package com.ziyo.finance.controller;

import com.ziyo.finance.dto.request.LoginRequest;
import com.ziyo.finance.dto.response.LoginResponse;
import com.ziyo.finance.dto.request.RegisterRequest;
import com.ziyo.finance.dto.response.UserResponse;
import com.ziyo.finance.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(@Valid @RequestBody RegisterRequest request){
        return authService.register(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request){
        return authService.login(request);
    }
}
