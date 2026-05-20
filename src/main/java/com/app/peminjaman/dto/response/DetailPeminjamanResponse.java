package com.app.peminjaman.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DetailPeminjamanResponse {
    private Integer idDetail;
    private BarangResponse barang;
    private Integer jumlah;
    private String kondisiKembali;
}
