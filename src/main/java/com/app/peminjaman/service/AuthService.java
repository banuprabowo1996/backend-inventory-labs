package com.app.peminjaman.service;

import com.app.peminjaman.dto.request.LoginRequest;
import com.app.peminjaman.dto.request.RegisterRequest;
import com.app.peminjaman.dto.response.AuthResponse;
import com.app.peminjaman.dto.response.UserResponse;
import com.app.peminjaman.entity.User;
import com.app.peminjaman.enums.RoleEnum;
import com.app.peminjaman.exception.BadRequestException;
import com.app.peminjaman.repository.UserRepository;
import com.app.peminjaman.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;
    private final AuthenticationManager authenticationManager;

    // Melakukan login dan menghasilkan JWT token
    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = (User) authentication.getPrincipal();
        String token = jwtTokenProvider.generateToken(user);

        return AuthResponse.builder()
                .token(token)
                .user(mapToUserResponse(user))
                .build();
    }

    // Mendaftarkan user baru
    public UserResponse register(RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            throw new BadRequestException("Email sudah terdaftar");
        }

        User user = User.builder()
                .nama(request.getNama())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : RoleEnum.PEMINJAM)
                .build();

        User savedUser = userRepository.save(user);
        return mapToUserResponse(savedUser);
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .idUser(user.getIdUser())
                .nama(user.getNama())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
