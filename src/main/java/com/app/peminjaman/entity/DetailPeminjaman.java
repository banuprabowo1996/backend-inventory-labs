package com.app.peminjaman.entity;

import com.app.peminjaman.enums.KondisiEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "detail_peminjaman")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DetailPeminjaman {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail")
    private Integer idDetail;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_peminjaman", nullable = false)
    private Peminjaman peminjaman;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_barang", nullable = false)
    private Barang barang;

    @Column(nullable = false)
    @Builder.Default
    private Integer jumlah = 1;

    @Enumerated(EnumType.STRING)
    @Column(name = "kondisi_kembali")
    private KondisiEnum kondisiKembali;
}
