package com.quy.toranoshop.phuongthucthanhtoan.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PHUONGTHUCTHANHTOAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhuongThucThanhToan {

    @Id
    @Column(name = "MaPhuongThucThanhToan", length = 10, nullable = false)
    private String maPhuongThucThanhToan;

    @Column(name = "TenPhuongThucThanhToan", length = 100, nullable = false)
    private String tenPhuongThucThanhToan;
}
