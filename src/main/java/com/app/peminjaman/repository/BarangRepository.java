package com.app.peminjaman.repository;

import com.app.peminjaman.entity.Barang;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BarangRepository extends JpaRepository<Barang, Integer> {
    Optional<Barang> findByKodeBarang(String kodeBarang);
    
    @Query("SELECT b FROM Barang b WHERE LOWER(b.namaBarang) LIKE LOWER(CONCAT('%', :keyword, '%')) OR LOWER(b.kodeBarang) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Barang> searchByNamaOrKode(@Param("keyword") String keyword);
}
