package com.app.peminjaman.controller;

import com.app.peminjaman.dto.request.LoginRequest;
import com.app.peminjaman.dto.request.RegisterRequest;
import com.app.peminjaman.dto.response.ApiResponse;
import com.app.peminjaman.dto.response.AuthResponse;
import com.app.peminjaman.dto.response.UserResponse;
import com.app.peminjaman.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentication", description = "Endpoint untuk login dan register")
public class AuthController {

    private final AuthService authService;

    @Operation(summary = "Login user", description = "Melakukan login dan mendapatkan JWT token")
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("Login berhasil", response));
    }

    @Operation(summary = "Register user baru", description = "Mendaftarkan user baru ke sistem")
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse response = authService.register(request);
        return ResponseEntity.ok(ApiResponse.ok("Registrasi berhasil", response));
    }
}
