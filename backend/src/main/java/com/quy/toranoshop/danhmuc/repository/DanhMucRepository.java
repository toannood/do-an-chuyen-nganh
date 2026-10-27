package com.quy.toranoshop.danhmuc.repository;

import com.quy.toranoshop.danhmuc.entity.DanhMuc;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DanhMucRepository extends JpaRepository<DanhMuc, String> {
}
