package com.app.peminjaman.service;

import com.app.peminjaman.dto.request.DetailPeminjamanRequest;
import com.app.peminjaman.dto.response.DetailPeminjamanResponse;
import com.app.peminjaman.entity.Barang;
import com.app.peminjaman.entity.DetailPeminjaman;
import com.app.peminjaman.entity.Peminjaman;
import com.app.peminjaman.enums.KondisiEnum;
import com.app.peminjaman.exception.ResourceNotFoundException;
import com.app.peminjaman.repository.BarangRepository;
import com.app.peminjaman.repository.DetailPeminjamanRepository;
import com.app.peminjaman.repository.PeminjamanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DetailPeminjamanService {

    private final DetailPeminjamanRepository detailPeminjamanRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final BarangRepository barangRepository;
    private final BarangService barangService;

    // Mengambil detail peminjaman berdasarkan ID
    public DetailPeminjamanResponse getDetailById(Integer id) {
        DetailPeminjaman detail = detailPeminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Detail peminjaman tidak ditemukan dengan id: " + id));
        return mapToResponse(detail);
    }

    // Menambah detail ke peminjaman yang sudah ada
    @Transactional
    public DetailPeminjamanResponse createDetail(DetailPeminjamanRequest request, Integer idPeminjaman) {
        Peminjaman peminjaman = peminjamanRepository.findById(idPeminjaman)
                .orElseThrow(() -> new ResourceNotFoundException("Peminjaman tidak ditemukan dengan id: " + idPeminjaman));

        Barang barang = barangRepository.findById(request.getIdBarang())
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan dengan id: " + request.getIdBarang()));

        DetailPeminjaman detail = DetailPeminjaman.builder()
                .peminjaman(peminjaman)
                .barang(barang)
                .jumlah(request.getJumlah())
                .build();

        DetailPeminjaman saved = detailPeminjamanRepository.save(detail);
        return mapToResponse(saved);
    }

    // Update kondisi kembali barang pada detail peminjaman
    @Transactional
    public DetailPeminjamanResponse updateKondisiKembali(Integer id, KondisiEnum kondisiKembali) {
        DetailPeminjaman detail = detailPeminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Detail peminjaman tidak ditemukan dengan id: " + id));

        detail.setKondisiKembali(kondisiKembali);

        // Jika kondisi kembali RUSAK_BERAT, update kondisi barang
        if (kondisiKembali == KondisiEnum.RUSAK_BERAT) {
            Barang barang = detail.getBarang();
            barang.setKondisi(KondisiEnum.RUSAK_BERAT);
            barangRepository.save(barang);
        }

        DetailPeminjaman saved = detailPeminjamanRepository.save(detail);
        return mapToResponse(saved);
    }

    // Menghapus detail peminjaman
    public void deleteDetail(Integer id) {
        DetailPeminjaman detail = detailPeminjamanRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Detail peminjaman tidak ditemukan dengan id: " + id));
        detailPeminjamanRepository.delete(detail);
    }

    private DetailPeminjamanResponse mapToResponse(DetailPeminjaman detail) {
        return DetailPeminjamanResponse.builder()
                .idDetail(detail.getIdDetail())
                .barang(barangService.mapToResponse(detail.getBarang()))
                .jumlah(detail.getJumlah())
                .kondisiKembali(detail.getKondisiKembali() != null ? detail.getKondisiKembali().name() : null)
                .build();
    }
}
