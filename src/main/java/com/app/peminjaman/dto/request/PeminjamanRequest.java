package com.app.peminjaman.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class PeminjamanRequest {
    @NotNull(message = "Tanggal pinjam wajib diisi")
    private LocalDate tglPinjam;

    @NotNull(message = "Tanggal kembali wajib diisi")
    private LocalDate tglKembali;

    @NotEmpty(message = "Detail peminjaman tidak boleh kosong")
    private List<DetailPeminjamanRequest> details;

    private String catatan;
}
