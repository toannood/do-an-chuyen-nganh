package com.quy.toranoshop.sanpham.entity;

import com.quy.toranoshop.danhmuc.entity.DanhMuc;
import com.quy.toranoshop.enums.TinhTrang;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "SANPHAM")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SanPham {

    @Id
    @Column(name = "MaSanPham", nullable = false)
    private String maSanPham;

    @Column(name = "TenSanPham", nullable = false)
    private String tenSanPham;

    @Column(name = "TinhTrang")
    @Enumerated(EnumType.STRING)
    private TinhTrang tinhTrang;

    @Column(name = "ThuongHieu")
    private String thuongHieu;

    @Lob
    @Column(name = "MoTa", columnDefinition = "LONGTEXT")
    private String moTa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDanhMuc", nullable = false)
    private DanhMuc danhMuc;
}
