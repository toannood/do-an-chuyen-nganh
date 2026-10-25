package com.quy.toranoshop.mau.entity;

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
@Table(name = "MAU")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Mau {

    @Id
    @Column(name = "MaMau", length = 10, nullable = false)
    private String maMau;

    @Column(name = "TenMau", length = 50, nullable = false)
    private String tenMau;
}
