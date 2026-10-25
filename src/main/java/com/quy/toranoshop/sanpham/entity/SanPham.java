package com.quy.toranoshop.sanpham.entity;

import com.quy.toranoshop.danhmuc.entity.DanhMuc;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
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
    @Column(name = "MaSanPham", length = 10, nullable = false)
    private String maSanPham;

    @Column(name = "TenSanPham", length = 255, nullable = false)
    private String tenSanPham;

    @Column(name = "TinhTrang", length = 50)
    private String tinhTrang;

    @Column(name = "ThuongHieu", length = 100)
    private String thuongHieu;

    @Lob
    @Column(name = "MoTa", columnDefinition = "LONGTEXT")
    private String moTa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDanhMuc", nullable = false)
    private DanhMuc danhMuc;
}
