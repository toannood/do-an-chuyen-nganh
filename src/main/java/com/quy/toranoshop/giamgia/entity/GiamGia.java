package com.quy.toranoshop.giamgia.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "GIAMGIA")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GiamGia {

    @Id
    @Column(name = "MaGiamGia", length = 10, nullable = false)
    private String maGiamGia;

    @Column(name = "GiaTriGiam", precision = 18, scale = 2)
    private BigDecimal giaTriGiam;

    @Column(name = "NgayBatDau")
    private LocalDateTime ngayBatDau;

    @Column(name = "NgayKetThuc")
    private LocalDateTime ngayKetThuc;

    @Column(name = "LoaiHinhGiamGia", length = 50)
    private String loaiHinhGiamGia;
}
