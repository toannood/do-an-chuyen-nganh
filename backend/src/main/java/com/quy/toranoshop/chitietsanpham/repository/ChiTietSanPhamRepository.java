package com.quy.toranoshop.chitietsanpham.repository;

import com.quy.toranoshop.chitietsanpham.entity.ChiTietSanPham;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ChiTietSanPhamRepository extends JpaRepository<ChiTietSanPham, Long> {
    List<ChiTietSanPham> findBySanPham_MaSanPham(Long maSanPham);
}
