package com.app.peminjaman.controller;

import com.app.peminjaman.dto.request.KategoriRequest;
import com.app.peminjaman.dto.response.ApiResponse;
import com.app.peminjaman.dto.response.KategoriResponse;
import com.app.peminjaman.service.KategoriService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/kategori")
@RequiredArgsConstructor
@Tag(name = "Kategori", description = "Endpoint untuk mengelola kategori barang (akses: ADMIN, PETUGAS)")
public class KategoriController {

    private final KategoriService kategoriService;

    @Operation(summary = "List semua kategori")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<List<KategoriResponse>>> getAllKategori() {
        List<KategoriResponse> kategoriList = kategoriService.getAllKategori();
        return ResponseEntity.ok(ApiResponse.ok("Data kategori berhasil diambil", kategoriList));
    }

    @Operation(summary = "Detail kategori by ID")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<KategoriResponse>> getKategoriById(@PathVariable Integer id) {
        KategoriResponse kategori = kategoriService.getKategoriById(id);
        return ResponseEntity.ok(ApiResponse.ok("Data kategori ditemukan", kategori));
    }

    @Operation(summary = "Tambah kategori baru")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<KategoriResponse>> createKategori(@Valid @RequestBody KategoriRequest request) {
        KategoriResponse kategori = kategoriService.createKategori(request);
        return ResponseEntity.ok(ApiResponse.ok("Kategori berhasil ditambahkan", kategori));
    }

    @Operation(summary = "Update kategori")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<KategoriResponse>> updateKategori(@PathVariable Integer id, @Valid @RequestBody KategoriRequest request) {
        KategoriResponse kategori = kategoriService.updateKategori(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Kategori berhasil diupdate", kategori));
    }

    @Operation(summary = "Hapus kategori")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<Void>> deleteKategori(@PathVariable Integer id) {
        kategoriService.deleteKategori(id);
        return ResponseEntity.ok(ApiResponse.ok("Kategori berhasil dihapus", null));
    }
}
