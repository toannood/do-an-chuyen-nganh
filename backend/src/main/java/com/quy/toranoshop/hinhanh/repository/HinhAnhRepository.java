package com.quy.toranoshop.hinhanh.repository;

import com.quy.toranoshop.hinhanh.entity.HinhAnh;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HinhAnhRepository extends JpaRepository<HinhAnh, Long> {
    List<HinhAnh> findBySanPham_MaSanPham(Long maSanPham);
    void deleteBySanPham_MaSanPham(Long maSanPham);
}
