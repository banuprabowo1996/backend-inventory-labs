package com.app.peminjaman.repository;

import com.app.peminjaman.entity.Peminjaman;
import com.app.peminjaman.enums.StatusPeminjamanEnum;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PeminjamanRepository extends JpaRepository<Peminjaman, Integer> {
    List<Peminjaman> findByPeminjamIdUser(Integer idUser);
    List<Peminjaman> findByStatusIn(List<StatusPeminjamanEnum> statuses);
}
