package com.app.peminjaman.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class BarangResponse {
    private Integer idBarang;
    private KategoriResponse kategori;
    private String namaBarang;
    private String kodeBarang;
    private Integer jumlahTotal;
    private Integer jumlahTersedia;
    private String kondisi;
    private String lokasi;
}
