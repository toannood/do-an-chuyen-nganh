package com.quy.toranoshop.kichthuoc.entity;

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
@Table(name = "KICHTHUOC")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KichThuoc {

    @Id
    @Column(name = "MaKichThuoc", length = 10, nullable = false)
    private String maKichThuoc;

    @Column(name = "TenKichThuoc", length = 30, nullable = false)
    private String tenKichThuoc;
}
