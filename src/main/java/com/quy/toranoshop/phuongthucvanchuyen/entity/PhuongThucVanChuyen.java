package com.quy.toranoshop.phuongthucvanchuyen.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "PHUONGTHUCVANCHUYEN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PhuongThucVanChuyen {

    @Id
    @Column(name = "MaPhuongThucVanChuyen", length = 10, nullable = false)
    private String maPhuongThucVanChuyen;

    @Column(name = "TenPhuongThucVanChuyen", length = 100, nullable = false)
    private String tenPhuongThucVanChuyen;

    @Builder.Default
    @Column(name = "PhiVanChuyen", precision = 18, scale = 2, nullable = false)
    private BigDecimal phiVanChuyen = BigDecimal.ZERO;
}
