package com.app.peminjaman.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class KategoriRequest {
    @NotBlank(message = "Nama kategori wajib diisi")
    private String namaKategori;

    private String deskripsi;
}
