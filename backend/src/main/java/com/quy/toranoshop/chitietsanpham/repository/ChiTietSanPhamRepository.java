package com.quy.toranoshop.chitietsanpham.repository;

import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.entity.ChiTietSanPham;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChiTietSanPhamRepository extends JpaRepository<ChiTietSanPham, Long> {
    List<ChiTietSanPham> findBySanPham_MaSanPham(Long maSanPham);
}
