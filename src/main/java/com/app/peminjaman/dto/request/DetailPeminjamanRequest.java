package com.app.peminjaman.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DetailPeminjamanRequest {
    @NotNull(message = "ID Barang wajib diisi")
    private Integer idBarang;

    @NotNull
    @Min(value = 1, message = "Jumlah minimal 1")
    private Integer jumlah;
}
