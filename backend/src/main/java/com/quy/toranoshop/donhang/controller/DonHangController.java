package com.quy.toranoshop.donhang.controller;

import com.quy.toranoshop.common.dto.ApiResponse;
import com.quy.toranoshop.donhang.dto.DonHangRequest;
import com.quy.toranoshop.donhang.dto.DonHangResponse;
import com.quy.toranoshop.donhang.service.DonHangService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/don-hang")
@RequiredArgsConstructor
public class DonHangController {

    private final DonHangService donHangService;

    @PostMapping
    public ApiResponse<DonHangResponse> taoDonHang(@Valid @RequestBody DonHangRequest request) {
        return ApiResponse.success("Đặt hàng thành công", donHangService.taoDonHang(request));
    }

    @GetMapping("/{id}")
    public ApiResponse<DonHangResponse> layChiTietDonHang(@PathVariable Long id) {
        return ApiResponse.success(donHangService.layChiTietDonHang(id));
    }

    @GetMapping
    public ApiResponse<List<DonHangResponse>> layLichSuDonHang(
            @RequestParam(value = "maTaiKhoan", required = false) Long maTaiKhoan,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "soDienThoai", required = false) String soDienThoai) {
        return ApiResponse.success(donHangService.layLichSuDonHang(maTaiKhoan, email, soDienThoai));
    }
}
