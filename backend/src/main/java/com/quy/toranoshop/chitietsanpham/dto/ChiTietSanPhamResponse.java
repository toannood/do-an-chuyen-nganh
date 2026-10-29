package com.quy.toranoshop.chitietsanpham.dto;

import com.quy.toranoshop.enums.TinhTrang;
import com.quy.toranoshop.sanpham.entity.SanPham;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChiTietSanPhamResponse {
    private Long id;
    private Long maSanPham;
    private String tenSanPham;
    private Long maMau;
    private String tenMau;
    private Long maKichThuoc;
    private String tenKichThuoc;
    private Integer soLuongTon;
    private BigDecimal donGia;
    private TinhTrang tinhTrang;
}
