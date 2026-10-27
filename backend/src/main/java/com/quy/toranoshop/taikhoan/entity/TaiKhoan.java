package com.quy.toranoshop.taikhoan.entity;

import com.quy.toranoshop.enums.LoaiTaiKhoan;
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
@Table(name = "TAIKHOAN")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TaiKhoan {

    @Id
    @Column(name = "MaTaiKhoan", nullable = false)
    private String maTaiKhoan;

    @Column(name = "Email")
    private String email;

    @Column(name = "MatKhau", nullable = false)
    private String matKhau;

    @Column(name = "LoaiTaiKhoan")
    private LoaiTaiKhoan loaiTaiKhoan;
}
