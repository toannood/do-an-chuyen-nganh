package com.quy.toranoshop.donhang.entity;

import com.quy.toranoshop.diachi.entity.DiaChi;
import com.quy.toranoshop.enums.TrangThaiDonHang;
import com.quy.toranoshop.enums.TrangThaiThanhToan;
import com.quy.toranoshop.giamgia.entity.GiamGia;
import com.quy.toranoshop.khachhang.entity.KhachHang;
import com.quy.toranoshop.nhanvien.entity.NhanVien;
import com.quy.toranoshop.phuongthucthanhtoan.entity.PhuongThucThanhToan;
import com.quy.toranoshop.phuongthucvanchuyen.entity.PhuongThucVanChuyen;
import jakarta.persistence.*;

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
    @Column(name = "MaDonHang", nullable = false)
    private String maDonHang;

    @Builder.Default
    @Column(name = "NgayLap", nullable = false)
    private LocalDateTime ngayLap = LocalDateTime.now();

    @Column(name = "GhiChu")
    private String ghiChu;

    @Builder.Default
    @Column(name = "ThanhTien", nullable = false)
    private BigDecimal thanhTien = BigDecimal.ZERO;

    @Column(name = "TrangThai")
    @Enumerated(EnumType.STRING)
    private TrangThaiDonHang trangThai;

    @Column(name = "TrangThaiThanhToan")
    @Enumerated(EnumType.STRING)
    private TrangThaiThanhToan trangThaiThanhToan;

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
