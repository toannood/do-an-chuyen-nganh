package com.quy.toranoshop.danhmuc.entity;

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
@Table(name = "DANHMUC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DanhMuc {

    @Id
    @Column(name = "MaDanhMuc", length = 10, nullable = false)
    private String maDanhMuc;

    @Column(name = "TenDanhMuc", length = 100, nullable = false)
    private String tenDanhMuc;
}
