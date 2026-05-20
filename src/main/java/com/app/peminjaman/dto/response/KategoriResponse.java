package com.app.peminjaman.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class KategoriResponse {
    private Integer idKategori;
    private String namaKategori;
    private String deskripsi;
}
