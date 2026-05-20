package com.app.peminjaman.controller;

import com.app.peminjaman.dto.request.DetailPeminjamanRequest;
import com.app.peminjaman.dto.response.ApiResponse;
import com.app.peminjaman.dto.response.DetailPeminjamanResponse;
import com.app.peminjaman.enums.KondisiEnum;
import com.app.peminjaman.service.DetailPeminjamanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/detail-peminjaman")
@RequiredArgsConstructor
@Tag(name = "Detail Peminjaman", description = "Endpoint untuk mengelola detail peminjaman")
public class DetailPeminjamanController {

    private final DetailPeminjamanService detailPeminjamanService;

    @Operation(summary = "Detail peminjaman by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DetailPeminjamanResponse>> getDetailById(@PathVariable Integer id) {
        DetailPeminjamanResponse detail = detailPeminjamanService.getDetailById(id);
        return ResponseEntity.ok(ApiResponse.ok("Data detail peminjaman ditemukan", detail));
    }

    @Operation(summary = "Tambah detail ke peminjaman")
    @PostMapping
    public ResponseEntity<ApiResponse<DetailPeminjamanResponse>> createDetail(
            @Valid @RequestBody DetailPeminjamanRequest request,
            @RequestParam Integer idPeminjaman) {
        DetailPeminjamanResponse detail = detailPeminjamanService.createDetail(request, idPeminjaman);
        return ResponseEntity.ok(ApiResponse.ok("Detail peminjaman berhasil ditambahkan", detail));
    }

    @Operation(summary = "Update kondisi kembali barang")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DetailPeminjamanResponse>> updateKondisiKembali(
            @PathVariable Integer id,
            @RequestBody Map<String, String> body) {
        KondisiEnum kondisi = KondisiEnum.valueOf(body.get("kondisiKembali"));
        DetailPeminjamanResponse detail = detailPeminjamanService.updateKondisiKembali(id, kondisi);
        return ResponseEntity.ok(ApiResponse.ok("Kondisi kembali berhasil diupdate", detail));
    }

    @Operation(summary = "Hapus detail peminjaman")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteDetail(@PathVariable Integer id) {
        detailPeminjamanService.deleteDetail(id);
        return ResponseEntity.ok(ApiResponse.ok("Detail peminjaman berhasil dihapus", null));
    }
}
