package com.app.peminjaman.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
@Builder
public class PeminjamanResponse {
    private Integer idPeminjaman;
    private UserResponse peminjam;
    private UserResponse petugas;
    private LocalDate tglPinjam;
    private LocalDate tglKembali;
    private String status;
    private String catatan;
    private List<DetailPeminjamanResponse> details;
}
