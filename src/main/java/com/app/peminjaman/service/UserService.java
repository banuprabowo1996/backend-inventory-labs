package com.app.peminjaman.service;

import com.app.peminjaman.dto.response.UserResponse;
import com.app.peminjaman.entity.User;
import com.app.peminjaman.exception.ResourceNotFoundException;
import com.app.peminjaman.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Mengambil semua user
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mengambil user berdasarkan ID
    public UserResponse getUserById(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan dengan id: " + id));
        return mapToResponse(user);
    }

    // Mengupdate data user
    public UserResponse updateUser(Integer id, UserResponse request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan dengan id: " + id));

        if (request.getNama() != null) {
            user.setNama(request.getNama());
        }
        if (request.getEmail() != null) {
            user.setEmail(request.getEmail());
        }

        User updatedUser = userRepository.save(user);
        return mapToResponse(updatedUser);
    }

    // Menghapus user
    public void deleteUser(Integer id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User tidak ditemukan dengan id: " + id));
        userRepository.delete(user);
    }

    private UserResponse mapToResponse(User user) {
        return UserResponse.builder()
                .idUser(user.getIdUser())
                .nama(user.getNama())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();
    }
}
