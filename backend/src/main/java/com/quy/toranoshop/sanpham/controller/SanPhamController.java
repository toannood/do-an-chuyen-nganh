package com.quy.toranoshop.sanpham.controller;

import com.quy.toranoshop.common.dto.ApiResponse;
import com.quy.toranoshop.sanpham.dto.SanPhamRequest;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.sanpham.service.SanPhamService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/san-pham")
@RequiredArgsConstructor
public class SanPhamController {
    private final SanPhamService sanPhamService;
    @GetMapping
    public ApiResponse<List<SanPhamResponse>> getAll() {
        return ApiResponse.success(sanPhamService.getAllSanPham());
    }
    @GetMapping("/{maSanPham}")
    public ApiResponse<SanPhamResponse> getById(@PathVariable Long maSanPham) {
        return ApiResponse.success(sanPhamService.getSanPhamById(maSanPham));
    }
    @PostMapping
    public ApiResponse<SanPhamResponse> create(@RequestBody SanPhamRequest request) {
        return ApiResponse.success("Thêm mới sản shim thành công", sanPhamService.create(request));
    }
    @PutMapping("/{maSanPham}")
    public ApiResponse<SanPhamResponse> update(@PathVariable Long maSanPham, @RequestBody SanPhamRequest request) {
        return ApiResponse.success("Cập nhật sản phẩm thành công", sanPhamService.update(maSanPham, request));
    }
    @DeleteMapping("/{maSanPham}")
    public ApiResponse<Void> delete(@PathVariable Long maSanPham) {
        sanPhamService.deleteSanPham(maSanPham);
        return ApiResponse.success("Xóa sản phẩm thành công");
    }
}
