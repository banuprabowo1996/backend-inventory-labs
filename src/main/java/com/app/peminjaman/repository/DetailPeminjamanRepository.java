package com.app.peminjaman.repository;

import com.app.peminjaman.entity.DetailPeminjaman;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DetailPeminjamanRepository extends JpaRepository<DetailPeminjaman, Integer> {
    List<DetailPeminjaman> findByBarangIdBarang(Integer idBarang);
}
