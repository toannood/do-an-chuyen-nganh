package com.quy.toranoshop.khachhang.repository;

import com.quy.toranoshop.khachhang.entity.KhachHang;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface KhachHangRepository extends JpaRepository<KhachHang, Long> {
    Optional<KhachHang> findByTaiKhoan_MaTaiKhoan(Long maTaiKhoan);
    Optional<KhachHang> findByEmail(String email);
}
