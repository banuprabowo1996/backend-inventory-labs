package com.app.peminjaman.service;

import com.app.peminjaman.dto.request.DetailPeminjamanRequest;
import com.app.peminjaman.dto.request.PeminjamanRequest;
import com.app.peminjaman.dto.response.DetailPeminjamanResponse;
import com.app.peminjaman.dto.response.PeminjamanResponse;
import com.app.peminjaman.dto.response.UserResponse;
import com.app.peminjaman.entity.*;
import com.app.peminjaman.enums.KondisiEnum;
import com.app.peminjaman.enums.StatusPeminjamanEnum;
import com.app.peminjaman.exception.BadRequestException;
import com.app.peminjaman.exception.ResourceNotFoundException;
import com.app.peminjaman.repository.BarangRepository;
import com.app.peminjaman.repository.PeminjamanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PeminjamanService {

    private final PeminjamanRepository peminjamanRepository;
    private final BarangRepository barangRepository;
    private final BarangService barangService;

    // Mengambil semua peminjaman
    public List<PeminjamanResponse> getAllPeminjaman() {
        return peminjamanRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mengambil peminjaman berdasarkan ID beserta detail
    public PeminjamanResponse getPeminjamanById(Integer id) {
        Peminjaman peminjaman = peminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + id));
        return mapToResponse(peminjaman);
    }

    // Mengambil peminjaman milik user login
    public List<PeminjamanResponse> getMyPeminjaman(Integer userId) {
        return peminjamanRepository.findByPeminjamIdUser(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Membuat pengajuan peminjaman baru
    @Transactional
    public PeminjamanResponse createPeminjaman(PeminjamanRequest request, User peminjam) {
        // Validasi tanggal
        if (!request.getTglKembali().isAfter(request.getTglPinjam())) {
            throw new BadRequestException("Tanggal kembali harus setelah tanggal pinjam");
        }

        // Validasi ketersediaan setiap barang
        List<DetailPeminjaman> detailList = new ArrayList<>();
        for (DetailPeminjamanRequest detailReq : request.getDetails()) {
            Barang barang = barangRepository.findById(detailReq.getIdBarang())
                    .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan dengan id: " + detailReq.getIdBarang()));

            if (barang.getJumlahTersedia() < detailReq.getJumlah()) {
                throw new BadRequestException("Stok barang '" + barang.getNamaBarang() + "' tidak mencukupi. Tersedia: " + barang.getJumlahTersedia());
            }

            DetailPeminjaman detail = DetailPeminjaman.builder()
                    .barang(barang)
                    .jumlah(detailReq.getJumlah())
                    .build();
            detailList.add(detail);
        }

        // Buat peminjaman dengan status MENUNGGU
        Peminjaman peminjaman = Peminjaman.builder()
                .peminjam(peminjam)
                .tglPinjam(request.getTglPinjam())
                .tglKembali(request.getTglKembali())
                .status(StatusPeminjamanEnum.MENUNGGU)
                .catatan(request.getCatatan())
                .details(detailList)
                .build();

        // Set relasi balik
        detailList.forEach(d -> d.setPeminjaman(peminjaman));

        Peminjaman saved = peminjamanRepository.save(peminjaman);
        return mapToResponse(saved);
    }

    // Menyetujui peminjaman dan mengurangi stok
    @Transactional
    public PeminjamanResponse approvePeminjaman(Integer id, User petugas) {
        Peminjaman peminjaman = peminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + id));

        if (peminjaman.getStatus() != StatusPeminjamanEnum.MENUNGGU) {
            throw new BadRequestException("Peminjaman tidak dalam status MENUNGGU");
        }

        // Validasi stok masih cukup lalu kurangi
        for (DetailPeminjaman detail : peminjaman.getDetails()) {
            Barang barang = detail.getBarang();
            if (barang.getJumlahTersedia() < detail.getJumlah()) {
                throw new BadRequestException("Stok barang '" + barang.getNamaBarang() + "' tidak mencukupi untuk disetujui");
            }
            barang.setJumlahTersedia(barang.getJumlahTersedia() - detail.getJumlah());
            barangRepository.save(barang);
        }

        peminjaman.setStatus(StatusPeminjamanEnum.DISETUJUI);
        peminjaman.setPetugas(petugas);

        Peminjaman saved = peminjamanRepository.save(peminjaman);
        return mapToResponse(saved);
    }

    // Menolak peminjaman (stok tidak berubah)
    @Transactional
    public PeminjamanResponse rejectPeminjaman(Integer id, User petugas) {
        Peminjaman peminjaman = peminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + id));

        if (peminjaman.getStatus() != StatusPeminjamanEnum.MENUNGGU) {
            throw new BadRequestException("Peminjaman tidak dalam status MENUNGGU");
        }

        peminjaman.setStatus(StatusPeminjamanEnum.DITOLAK);
        peminjaman.setPetugas(petugas);

        Peminjaman saved = peminjamanRepository.save(peminjaman);
        return mapToResponse(saved);
    }

    // Proses pengembalian barang: tambah stok kembali, update kondisi
    @Transactional
    public PeminjamanResponse returnPeminjaman(Integer id, List<DetailPeminjamanRequest> returnDetails) {
        Peminjaman peminjaman = peminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + id));

        if (peminjaman.getStatus() != StatusPeminjamanEnum.DISETUJUI && peminjaman.getStatus() != StatusPeminjamanEnum.DIPINJAM) {
            throw new BadRequestException("Peminjaman tidak dalam status DISETUJUI/DIPINJAM");
        }

        // Tambah kembali stok dan update kondisi_kembali
        for (DetailPeminjaman detail : peminjaman.getDetails()) {
            Barang barang = detail.getBarang();
            barang.setJumlahTersedia(barang.getJumlahTersedia() + detail.getJumlah());

            // Cari kondisi kembali dari request jika tersedia
            if (returnDetails != null) {
                returnDetails.stream()
                        .filter(rd -> rd.getIdBarang().equals(barang.getIdBarang()))
                        .findFirst()
                        .ifPresent(rd -> {
                            // kondisi_kembali dikirim via field jumlah sebagai placeholder
                            // Akan di-handle di controller via parameter terpisah
                        });
            }

            barangRepository.save(barang);
        }

        peminjaman.setStatus(StatusPeminjamanEnum.DIKEMBALIKAN);
        Peminjaman saved = peminjamanRepository.save(peminjaman);
        return mapToResponse(saved);
    }

    // Proses pengembalian barang dengan kondisi kembali per detail
    @Transactional
    public PeminjamanResponse returnPeminjamanWithKondisi(Integer id, List<ReturnDetailRequest> returnDetails) {
        Peminjaman peminjaman = peminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + id));

        if (peminjaman.getStatus() != StatusPeminjamanEnum.DISETUJUI && peminjaman.getStatus() != StatusPeminjamanEnum.DIPINJAM) {
            throw new BadRequestException("Peminjaman tidak dalam status DISETUJUI/DIPINJAM");
        }

        for (DetailPeminjaman detail : peminjaman.getDetails()) {
            Barang barang = detail.getBarang();
            // Tambah kembali stok
            barang.setJumlahTersedia(barang.getJumlahTersedia() + detail.getJumlah());

            // Update kondisi_kembali jika ada di request
            if (returnDetails != null) {
                returnDetails.stream()
                        .filter(rd -> rd.getIdDetail().equals(detail.getIdDetail()))
                        .findFirst()
                        .ifPresent(rd -> {
                            detail.setKondisiKembali(rd.getKondisiKembali());
                            // Jika kondisi kembali RUSAK_BERAT, update kondisi barang
                            if (rd.getKondisiKembali() == KondisiEnum.RUSAK_BERAT) {
                                barang.setKondisi(KondisiEnum.RUSAK_BERAT);
                            }
                        });
            }

            barangRepository.save(barang);
        }

        peminjaman.setStatus(StatusPeminjamanEnum.DIKEMBALIKAN);
        Peminjaman saved = peminjamanRepository.save(peminjaman);
        return mapToResponse(saved);
    }

    private PeminjamanResponse mapToResponse(Peminjaman peminjaman) {
        List<DetailPeminjamanResponse> detailResponses = null;
        if (peminjaman.getDetails() != null) {
            detailResponses = peminjaman.getDetails().stream()
                    .map(detail -> DetailPeminjamanResponse.builder()
                            .idDetail(detail.getIdDetail())
                            .barang(barangService.mapToResponse(detail.getBarang()))
                            .jumlah(detail.getJumlah())
                            .kondisiKembali(detail.getKondisiKembali() != null ? detail.getKondisiKembali().name() : null)
                            .build())
                    .collect(Collectors.toList());
        }

        UserResponse petugasResponse = null;
        if (peminjaman.getPetugas() != null) {
            petugasResponse = UserResponse.builder()
                    .idUser(peminjaman.getPetugas().getIdUser())
                    .nama(peminjaman.getPetugas().getNama())
                    .email(peminjaman.getPetugas().getEmail())
                    .role(peminjaman.getPetugas().getRole().name())
                    .build();
        }

        return PeminjamanResponse.builder()
                .idPeminjaman(peminjaman.getIdPeminjaman())
                .peminjam(UserResponse.builder()
                        .idUser(peminjaman.getPeminjam().getIdUser())
                        .nama(peminjaman.getPeminjam().getNama())
                        .email(peminjaman.getPeminjam().getEmail())
                        .role(peminjaman.getPeminjam().getRole().name())
                        .build())
                .petugas(petugasResponse)
                .tglPinjam(peminjaman.getTglPinjam())
                .tglKembali(peminjaman.getTglKembali())
                .status(peminjaman.getStatus().name())
                .catatan(peminjaman.getCatatan())
                .details(detailResponses)
                .build();
    }

    // Inner class untuk request pengembalian dengan kondisi
    @lombok.Data
    public static class ReturnDetailRequest {
        private Integer idDetail;
        private KondisiEnum kondisiKembali;
    }
}
