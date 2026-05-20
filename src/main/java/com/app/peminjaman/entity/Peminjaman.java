package com.app.peminjaman.entity;

import com.app.peminjaman.enums.StatusPeminjamanEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "peminjaman")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Peminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_peminjaman")
    private Integer idPeminjaman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_peminjam", nullable = false)
    private User peminjam;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_petugas")
    private User petugas;

    @Column(name = "tgl_pinjam", nullable = false)
    private LocalDate tglPinjam;

    @Column(name = "tgl_kembali", nullable = false)
    private LocalDate tglKembali;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusPeminjamanEnum status = StatusPeminjamanEnum.MENUNGGU;

    @Column(columnDefinition = "TEXT")
    private String catatan;

    @OneToMany(mappedBy = "peminjaman", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<DetailPeminjaman> details;
}
