package com.quy.toranoshop.phuongthucthanhtoan.service;

import com.quy.toranoshop.phuongthucthanhtoan.dto.PhuongThucThanhToanResponse;
import com.quy.toranoshop.phuongthucthanhtoan.entity.PhuongThucThanhToan;
import com.quy.toranoshop.phuongthucthanhtoan.repository.PhuongThucThanhToanRepository;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PhuongThucThanhToanService {

    private static final Map<Long, String> CANONICAL_NAMES_BY_ID = Map.of(
            1L, "Thanh toán khi nhận hàng (COD)",
            2L, "Chuyển khoản Ngân hàng (VietQR)",
            3L, "Ví điện tử VNPAY",
            4L, "Thẻ Quốc Tế (Visa / Mastercard)"
    );

    private final PhuongThucThanhToanRepository phuongThucThanhToanRepository;

    @EventListener(ApplicationReadyEvent.class)
    @Transactional
    public void tuDongSuaLoiMaHoaTiengViet() {
        List<PhuongThucThanhToan> danhSach = phuongThucThanhToanRepository.findAll();
        for (PhuongThucThanhToan item : danhSach) {
            String tenChuan = chuanHoaTenPhuongThuc(item.getMaPhuongThucThanhToan(), item.getTenPhuongThucThanhToan());
            if (tenChuan != null && !tenChuan.equals(item.getTenPhuongThucThanhToan())) {
                item.setTenPhuongThucThanhToan(tenChuan);
                phuongThucThanhToanRepository.save(item);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<PhuongThucThanhToanResponse> layDanhSach() {
        return phuongThucThanhToanRepository.findAll().stream()
                .map(item -> PhuongThucThanhToanResponse.builder()
                        .maPhuongThucThanhToan(item.getMaPhuongThucThanhToan())
                        .tenPhuongThucThanhToan(chuanHoaTenPhuongThuc(
                                item.getMaPhuongThucThanhToan(),
                                item.getTenPhuongThucThanhToan()
                        ))
                        .build())
                .toList();
    }

    public static String chuanHoaTenPhuongThuc(Long id, String rawName) {
        if (rawName == null || rawName.isBlank()) {
            return CANONICAL_NAMES_BY_ID.getOrDefault(id, "");
        }
        String trimmed = rawName.trim();
        if (!trimmed.contains("?")) {
            return trimmed;
        }
        if (id != null && CANONICAL_NAMES_BY_ID.containsKey(id)) {
            return CANONICAL_NAMES_BY_ID.get(id);
        }
        String lower = trimmed.toLowerCase();
        if (lower.contains("cod")) {
            return "Thanh toán khi nhận hàng (COD)";
        }
        if (lower.contains("vietqr")) {
            return "Chuyển khoản Ngân hàng (VietQR)";
        }
        if (lower.contains("vnpay")) {
            return "Ví điện tử VNPAY";
        }
        if (lower.contains("visa") || lower.contains("mastercard")) {
            return "Thẻ Quốc Tế (Visa / Mastercard)";
        }
        return trimmed;
    }
}
