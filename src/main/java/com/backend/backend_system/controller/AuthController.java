package com.backend.backend_system.controller;

import com.backend.backend_system.common.result.Result;
import com.backend.backend_system.dto.LoginRequest;
import com.backend.backend_system.dto.LoginResponse;
import com.backend.backend_system.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> info() {
        return Result.ok(authService.getInfo());
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
