package com.quy.toranoshop.donhang.controller;

import com.quy.toranoshop.common.dto.ApiResponse;
import com.quy.toranoshop.donhang.dto.DonHangRequest;
import com.quy.toranoshop.donhang.dto.DonHangAdminFilterRequest;
import com.quy.toranoshop.donhang.dto.DonHangResponse;
import com.quy.toranoshop.donhang.service.DonHangService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PatchMapping;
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

    @GetMapping("/{id:\\d+}")
    public ApiResponse<DonHangResponse> layChiTietDonHang(@PathVariable Long id) {
        return ApiResponse.success(donHangService.layChiTietDonHang(id));
    }

    @PatchMapping("/{id:\\d+}/huy")
    public ApiResponse<DonHangResponse> huyDonHang(@PathVariable Long id) {
        return ApiResponse.success("Đã hủy đơn hàng thành công", donHangService.huyDonHang(id));
    }

    @GetMapping
    public ApiResponse<List<DonHangResponse>> layLichSuDonHang(
            @RequestParam(value = "maTaiKhoan", required = false) Long maTaiKhoan,
            @RequestParam(value = "email", required = false) String email,
            @RequestParam(value = "soDienThoai", required = false) String soDienThoai) {
        return ApiResponse.success(donHangService.layLichSuDonHang(maTaiKhoan, email, soDienThoai));
    }

    @GetMapping("/admin")
    public ApiResponse<List<DonHangResponse>> layTatCaDonHangAdmin(
            @RequestParam(value = "filterStatuses", required = false) Boolean filterStatuses,
            @RequestParam(value = "statuses", required = false) List<String> statuses,
            @RequestParam(value = "filterPayments", required = false) Boolean filterPayments,
            @RequestParam(value = "paid", required = false) List<Boolean> paid,
            @RequestParam(value = "dateFrom", required = false) java.time.LocalDate dateFrom,
            @RequestParam(value = "dateTo", required = false) java.time.LocalDate dateTo,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "filterProvinces", required = false) Boolean filterProvinces,
            @RequestParam(value = "provinceAliases", required = false) List<String> provinceAliases) {
        DonHangAdminFilterRequest filters = new DonHangAdminFilterRequest();
        filters.setFilterStatuses(filterStatuses);
        filters.setStatuses(statuses);
        filters.setFilterPayments(filterPayments);
        filters.setPaid(paid);
        filters.setDateFrom(dateFrom);
        filters.setDateTo(dateTo);
        filters.setKeyword(keyword);
        filters.setFilterProvinces(filterProvinces);
        filters.setProvinceAliases(provinceAliases);
        return ApiResponse.success(donHangService.layTatCaDonHangAdmin(filters));
    }

    @PatchMapping("/admin/{id}/duyet")
    public ApiResponse<DonHangResponse> duyetDonHangAdmin(@PathVariable Long id) {
        return ApiResponse.success("Đã duyệt đơn hàng", donHangService.duyetDonHangAdmin(id));
    }

    @PatchMapping("/admin/{id}/trang-thai")
    public ApiResponse<DonHangResponse> capNhatTrangThaiAdmin(
            @PathVariable Long id,
            @RequestParam("trangThai") com.quy.toranoshop.enums.TrangThaiDonHang trangThai) {
        return ApiResponse.success("Cập nhật trạng thái thành công", donHangService.capNhatTrangThaiAdmin(id, trangThai));
    }

    @DeleteMapping("/admin/{id}")
    public ApiResponse<Void> xoaDonHangAdmin(@PathVariable Long id) {
        donHangService.xoaDonHangAdmin(id);
        return ApiResponse.success("Đã xóa đơn hàng và hoàn lại tồn kho", null);
    }
}
