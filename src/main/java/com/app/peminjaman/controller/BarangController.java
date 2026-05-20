package com.app.peminjaman.controller;

import com.app.peminjaman.dto.request.BarangRequest;
import com.app.peminjaman.dto.response.ApiResponse;
import com.app.peminjaman.dto.response.BarangResponse;
import com.app.peminjaman.service.BarangService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/barang")
@RequiredArgsConstructor
@Tag(name = "Barang", description = "Endpoint untuk mengelola data barang")
public class BarangController {

    private final BarangService barangService;

    @Operation(summary = "List semua barang")
    @GetMapping
    public ResponseEntity<ApiResponse<List<BarangResponse>>> getAllBarang() {
        List<BarangResponse> barangList = barangService.getAllBarang();
        return ResponseEntity.ok(ApiResponse.ok("Data barang berhasil diambil", barangList));
    }

    @Operation(summary = "Detail barang by ID")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BarangResponse>> getBarangById(@PathVariable Integer id) {
        BarangResponse barang = barangService.getBarangById(id);
        return ResponseEntity.ok(ApiResponse.ok("Data barang ditemukan", barang));
    }

    @Operation(summary = "Cari barang berdasarkan nama atau kode")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<BarangResponse>>> searchBarang(@RequestParam("q") String keyword) {
        List<BarangResponse> barangList = barangService.searchBarang(keyword);
        return ResponseEntity.ok(ApiResponse.ok("Hasil pencarian barang", barangList));
    }

    @Operation(summary = "Tambah barang baru")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<BarangResponse>> createBarang(@Valid @RequestBody BarangRequest request) {
        BarangResponse barang = barangService.createBarang(request);
        return ResponseEntity.ok(ApiResponse.ok("Barang berhasil ditambahkan", barang));
    }

    @Operation(summary = "Update barang")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<BarangResponse>> updateBarang(@PathVariable Integer id, @Valid @RequestBody BarangRequest request) {
        BarangResponse barang = barangService.updateBarang(id, request);
        return ResponseEntity.ok(ApiResponse.ok("Barang berhasil diupdate", barang));
    }

    @Operation(summary = "Hapus barang")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<Void>> deleteBarang(@PathVariable Integer id) {
        barangService.deleteBarang(id);
        return ResponseEntity.ok(ApiResponse.ok("Barang berhasil dihapus", null));
    }
}
