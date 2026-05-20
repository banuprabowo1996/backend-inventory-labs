package com.app.peminjaman.service;

import com.app.peminjaman.dto.request.KategoriRequest;
import com.app.peminjaman.dto.response.KategoriResponse;
import com.app.peminjaman.entity.Kategori;
import com.app.peminjaman.exception.ResourceNotFoundException;
import com.app.peminjaman.repository.KategoriRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class KategoriService {

    private final KategoriRepository kategoriRepository;

    // Mengambil semua kategori
    public List<KategoriResponse> getAllKategori() {
        return kategoriRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    // Mengambil kategori berdasarkan ID
    public KategoriResponse getKategoriById(Integer id) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan dengan id: " + id));
        return mapToResponse(kategori);
    }

    // Menambah kategori baru
    public KategoriResponse createKategori(KategoriRequest request) {
        Kategori kategori = Kategori.builder()
                .namaKategori(request.getNamaKategori())
                .deskripsi(request.getDeskripsi())
                .build();

        Kategori saved = kategoriRepository.save(kategori);
        return mapToResponse(saved);
    }

    // Mengupdate kategori
    public KategoriResponse updateKategori(Integer id, KategoriRequest request) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan dengan id: " + id));

        kategori.setNamaKategori(request.getNamaKategori());
        kategori.setDeskripsi(request.getDeskripsi());

        Kategori updated = kategoriRepository.save(kategori);
        return mapToResponse(updated);
    }

    // Menghapus kategori
    public void deleteKategori(Integer id) {
        Kategori kategori = kategoriRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kategori tidak ditemukan dengan id: " + id));
        kategoriRepository.delete(kategori);
    }

    private KategoriResponse mapToResponse(Kategori kategori) {
        return KategoriResponse.builder()
                .idKategori(kategori.getIdKategori())
                .namaKategori(kategori.getNamaKategori())
                .deskripsi(kategori.getDeskripsi())
                .build();
    }
}
