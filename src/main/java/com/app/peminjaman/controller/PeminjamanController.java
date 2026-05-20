package com.app.peminjaman.controller;

import com.app.peminjaman.dto.request.PeminjamanRequest;
import com.app.peminjaman.dto.response.ApiResponse;
import com.app.peminjaman.dto.response.PeminjamanResponse;
import com.app.peminjaman.entity.User;
import com.app.peminjaman.service.PeminjamanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/peminjaman")
@RequiredArgsConstructor
@Tag(name = "Peminjaman", description = "Endpoint untuk mengelola peminjaman barang")
public class PeminjamanController {

    private final PeminjamanService peminjamanService;

    @Operation(summary = "List semua peminjaman")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PETUGAS')")
    public ResponseEntity<ApiResponse<List<PeminjamanResponse>>> getAllPeminjaman() {
        List<PeminjamanResponse> list = peminjamanService.getAllPeminjaman();
        return ResponseEntity.ok(ApiResponse.ok("Data peminjaman berhasil diambil", list));
    }

    @Operation(summary = "Detail peminjaman by ID beserta detail_peminjaman")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<PeminjamanResponse>> getPeminjamanById(@PathVariable Integer id) {
        PeminjamanResponse peminjaman = peminjamanService.getPeminjamanById(id);
        return ResponseEntity.ok(ApiResponse.ok("Data peminjaman ditemukan", peminjaman));
    }

    @Operation(summary = "Peminjaman milik user yang sedang login")
    @GetMapping("/my")
    @PreAuthorize("hasRole('PEMINJAM')")
    public ResponseEntity<ApiResponse<List<PeminjamanResponse>>> getMyPeminjaman(@AuthenticationPrincipal User user) {
        List<PeminjamanResponse> list = peminjamanService.getMyPeminjaman(user.getIdUser());
        return ResponseEntity.ok(ApiResponse.ok("Data peminjaman saya", list));
    }

    @Operation(summary = "Buat pengajuan peminjaman baru")
    @PostMapping
    @PreAuthorize("hasRole('PEMINJAM')")
    public ResponseEntity<ApiResponse<PeminjamanResponse>> createPeminjaman(
            @Valid @RequestBody PeminjamanRequest request,
            @AuthenticationPrincipal User user) {
        PeminjamanResponse peminjaman = peminjamanService.createPeminjaman(request, user);
        return ResponseEntity.ok(ApiResponse.ok("Peminjaman berhasil diajukan", peminjaman));
    }

    @Operation(summary = "Setujui peminjaman")
    @PutMapping("/{id}/setujui")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<ApiResponse<PeminjamanResponse>> approvePeminjaman(
            @PathVariable Integer id,
            @AuthenticationPrincipal User user) {
        PeminjamanResponse peminjaman = peminjamanService.approvePeminjaman(id, user);
        return ResponseEntity.ok(ApiResponse.ok("Peminjaman berhasil disetujui", peminjaman));
    }

    @Operation(summary = "Tolak peminjaman")
    @PutMapping("/{id}/tolak")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<ApiResponse<PeminjamanResponse>> rejectPeminjaman(
            @PathVariable Integer id,
            @AuthenticationPrincipal User user) {
        PeminjamanResponse peminjaman = peminjamanService.rejectPeminjaman(id, user);
        return ResponseEntity.ok(ApiResponse.ok("Peminjaman berhasil ditolak", peminjaman));
    }

    @Operation(summary = "Proses pengembalian barang")
    @PutMapping("/{id}/kembalikan")
    @PreAuthorize("hasAnyRole('PETUGAS', 'ADMIN')")
    public ResponseEntity<ApiResponse<PeminjamanResponse>> returnPeminjaman(
            @PathVariable Integer id,
            @RequestBody(required = false) List<PeminjamanService.ReturnDetailRequest> returnDetails) {
        PeminjamanResponse peminjaman = peminjamanService.returnPeminjamanWithKondisi(id, returnDetails);
        return ResponseEntity.ok(ApiResponse.ok("Barang berhasil dikembalikan", peminjaman));
    }
}
