package com.quy.toranoshop.donhang.entity;

import com.quy.toranoshop.diachi.entity.DiaChi;
import com.quy.toranoshop.giamgia.entity.GiamGia;
import com.quy.toranoshop.khachhang.entity.KhachHang;
import com.quy.toranoshop.nhanvien.entity.NhanVien;
import com.quy.toranoshop.phuongthucthanhtoan.entity.PhuongThucThanhToan;
import com.quy.toranoshop.phuongthucvanchuyen.entity.PhuongThucVanChuyen;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "DONHANG")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DonHang {

    @Id
    @Column(name = "MaDonHang", length = 10, nullable = false)
    private String maDonHang;

    @Builder.Default
    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap = LocalDateTime.now();

    @Column(name = "GhiChu", length = 500)
    private String ghiChu;

    @Builder.Default
    @Column(name = "ThanhTien", precision = 18, scale = 2, nullable = false)
    private BigDecimal thanhTien = BigDecimal.ZERO;

    @Column(name = "TrangThai", length = 50)
    private String trangThai;

    @Column(name = "TrangThaiThanhToan", length = 50)
    private String trangThaiThanhToan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaKhachHang", nullable = false)
    private KhachHang khachHang;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaNhanVien")
    private NhanVien nhanVien;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhuongThucThanhToan", nullable = false)
    private PhuongThucThanhToan phuongThucThanhToan;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaPhuongThucVanChuyen", nullable = false)
    private PhuongThucVanChuyen phuongThucVanChuyen;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaGiamGia")
    private GiamGia giamGia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MaDiaChi", nullable = false)
    private DiaChi diaChi;
}
