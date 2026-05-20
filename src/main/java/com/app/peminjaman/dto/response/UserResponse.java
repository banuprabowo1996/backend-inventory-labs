package com.app.peminjaman.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponse {
    private Integer idUser;
    private String nama;
    private String email;
    private String role;
}
