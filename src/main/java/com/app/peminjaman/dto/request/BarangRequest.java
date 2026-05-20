package com.app.peminjaman.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class BarangRequest {
    @NotBlank(message = "Nama barang wajib diisi")
    private String namaBarang;

    @NotBlank(message = "Kode barang wajib diisi")
    private String kodeBarang;

    @NotNull
    @Min(value = 0, message = "Jumlah tidak boleh negatif")
    private Integer jumlahTotal;

    @NotNull
    private Integer idKategori;

    private String lokasi;
}
