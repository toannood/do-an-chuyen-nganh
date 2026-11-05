package com.quy.toranoshop.giamgia.service;

import com.quy.toranoshop.enums.LoaiHinhGiamGia;
import com.quy.toranoshop.giamgia.dto.GiamGiaResponse;
import com.quy.toranoshop.giamgia.entity.GiamGia;
import com.quy.toranoshop.giamgia.repository.GiamGiaRepository;
import java.math.BigDecimal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GiamGiaService {

    private final GiamGiaRepository giamGiaRepository;

    public List<GiamGiaResponse> layDanhSachGiamGia() {
        return giamGiaRepository.findAll().stream()
                .map(this::mapToResponse)
                .toList();
    }

    private GiamGiaResponse mapToResponse(GiamGia g) {
        String code = "VOUCHER" + g.getMaGiamGia();
        String ten = "Giảm giá đặc biệt";
        BigDecimal minOrder = BigDecimal.valueOf(300000);

        if (g.getMaGiamGia() == 1L) {
            code = "TORANO50K";
            ten = "Giảm 50.000đ cho đơn từ 400.000đ";
            minOrder = BigDecimal.valueOf(400000);
        } else if (g.getMaGiamGia() == 2L) {
            code = "TORANO100K";
            ten = "Giảm 100.000đ cho đơn từ 800.000đ";
            minOrder = BigDecimal.valueOf(800000);
        } else if (g.getMaGiamGia() == 3L) {
            code = "GIAM10";
            ten = "Giảm 10% cho đơn từ 1.000.000đ";
            minOrder = BigDecimal.valueOf(1000000);
        }

        return GiamGiaResponse.builder()
                .maGiamGia(g.getMaGiamGia())
                .maCode(code)
                .tenGiamGia(ten)
                .giaTriGiam(g.getGiaTriGiam())
                .donHangToiThieu(minOrder)
                .ngayBatDau(g.getNgayBatDau())
                .ngayKetThuc(g.getNgayKetThuc())
                .loaiHinhGiamGia(g.getLoaiHinhGiamGia())
                .build();
    }
}
