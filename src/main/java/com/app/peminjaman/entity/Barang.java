package com.app.peminjaman.entity;

import com.app.peminjaman.enums.KondisiEnum;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "barang")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Barang {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_barang")
    private Integer idBarang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_kategori", nullable = false)
    private Kategori kategori;

    @Column(name = "nama_barang", nullable = false, length = 150)
    private String namaBarang;

    @Column(name = "kode_barang", nullable = false, unique = true, length = 50)
    private String kodeBarang;

    @Column(name = "jumlah_total", nullable = false)
    @Builder.Default
    private Integer jumlahTotal = 0;

    @Column(name = "jumlah_tersedia", nullable = false)
    @Builder.Default
    private Integer jumlahTersedia = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private KondisiEnum kondisi = KondisiEnum.BAIK;

    @Column(length = 100)
    private String lokasi;
}
