package com.quy.toranoshop.giamgia.repository;

import com.quy.toranoshop.giamgia.entity.GiamGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface GiamGiaRepository extends JpaRepository<GiamGia, Long> {
}
