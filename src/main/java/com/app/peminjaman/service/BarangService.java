package com.app.peminjaman.service;

import com.app.peminjaman.dto.request.BarangRequest;
import com.app.peminjaman.dto.response.BarangResponse;
import com.app.peminjaman.dto.response.KategoriResponse;
import com.app.peminjaman.entity.Barang;
import com.app.peminjaman.entity.Kategori;
import com.app.peminjaman.enums.StatusPeminjamanEnum;
import com.app.peminjaman.exception.BadRequestException;
import com.app.peminjaman.exception.ResourceNotFoundException;
import com.app.peminjaman.repository.BarangRepository;
import com.app.peminjaman.repository.DetailPeminjamanRepository;
import com.app.peminjaman.repository.KategoriRepository;
import com.app.peminjaman.repository.PeminjamanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BarangService {

    private final BarangRepository barangRepository;
    private final KategoriRepository kategoriRepository;
    private final PeminjamanRepository peminjamanRepository;
    private final DetailPeminjamanRepository detailPeminjamanRepository;

    // Mengambil semua barang
    public List<BarangResponse> getAllBarang() {
        return barangRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mengambil barang berdasarkan ID
    public BarangResponse getBarangById(Integer id) {
        Barang barang = barangRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan dengan id: " + id));
        return mapToResponse(barang);
    }

    // Mencari barang berdasarkan nama atau kode
    public List<BarangResponse> searchBarang(String keyword) {
        return barangRepository.searchByNamaOrKode(keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Menambah barang baru
    public BarangResponse createBarang(BarangRequest request) {
        Kategori kategori = kategoriRepository.findById(request.getIdKategori())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan dengan id: " + request.getIdKategori()));

        Barang barang = Barang.builder()
                .kategori(kategori)
                .namaBarang(request.getNamaBarang())
                .kodeBarang(request.getKodeBarang())
                .jumlahTotal(request.getJumlahTotal())
                .jumlahTersedia(request.getJumlahTotal())
                .lokasi(request.getLokasi())
                .build();

        Barang saved = barangRepository.save(barang);
        return mapToResponse(saved);
    }

    // Mengupdate barang
    public BarangResponse updateBarang(Integer id, BarangRequest request) {
        Barang barang = barangRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan dengan id: " + id));

        Kategori kategori = kategoriRepository.findById(request.getIdKategori())
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan dengan id: " + request.getIdKategori()));

        barang.setKategori(kategori);
        barang.setNamaBarang(request.getNamaBarang());
        barang.setKodeBarang(request.getKodeBarang());
        barang.setJumlahTotal(request.getJumlahTotal());
        barang.setLokasi(request.getLokasi());

        Barang updated = barangRepository.save(barang);
        return mapToResponse(updated);
    }

    // Menghapus barang, cek apakah ada peminjaman aktif
    public void deleteBarang(Integer id) {
        Barang barang = barangRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Barang tidak ditemukan dengan id: " + id));

        // Cek apakah ada peminjaman aktif yang menggunakan barang ini
        boolean hasActivePeminjaman = detailPeminjamanRepository.findByBarangIdBarang(id).stream()
                .anyMatch(detail -> {
                    StatusPeminjamanEnum status = detail.getPeminjaman().getStatus();
                    return status == StatusPeminjamanEnum.DISETUJUI || status == StatusPeminjamanEnum.DIPINJAM;
                });

        if (hasActivePeminjaman) {
            throw new BadRequestException("Barang tidak dapat dihapus karena masih ada peminjaman aktif");
        }

        barangRepository.delete(barang);
    }

    public BarangResponse mapToResponse(Barang barang) {
        return BarangResponse.builder()
                .idBarang(barang.getIdBarang())
                .kategori(KategoriResponse.builder()
                        .idKategori(barang.getKategori().getIdKategori())
                        .namaKategori(barang.getKategori().getNamaKategori())
                        .deskripsi(barang.getKategori().getDeskripsi())
                        .build())
                .namaBarang(barang.getNamaBarang())
                .kodeBarang(barang.getKodeBarang())
                .jumlahTotal(barang.getJumlahTotal())
                .jumlahTersedia(barang.getJumlahTersedia())
                .kondisi(barang.getKondisi().name())
                .lokasi(barang.getLokasi())
                .build();
    }
}
