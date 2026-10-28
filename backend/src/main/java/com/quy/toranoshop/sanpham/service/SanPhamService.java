package com.quy.toranoshop.sanpham.service;

import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.danhmuc.entity.DanhMuc;
import com.quy.toranoshop.danhmuc.repository.DanhMucRepository;
import com.quy.toranoshop.enums.ErrorCode;
import com.quy.toranoshop.hinhanh.entity.HinhAnh;
import com.quy.toranoshop.hinhanh.repository.HinhAnhRepository;
import com.quy.toranoshop.sanpham.dto.SanPhamRequest;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.sanpham.entity.SanPham;
import com.quy.toranoshop.sanpham.repository.SanPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

import static com.quy.toranoshop.enums.ErrorCode.SAN_PHAM_NOT_FOUND;

@Service
@RequiredArgsConstructor
public class SanPhamService {

    private final SanPhamRepository sanPhamRepository;
    private final HinhAnhRepository hinhAnhRepository;
    private final DanhMucRepository danhMucRepository;

    @Transactional(readOnly = true)
    public List<SanPhamResponse> getAllSanPham() {
        List<SanPham> sanPhamList = sanPhamRepository.findAll();
        List<SanPhamResponse> sanPhams = new ArrayList<>();
        for (SanPham sanPham : sanPhamList) {
            sanPhams.add(toResponse(sanPham));
        }
        return sanPhams;
    }

    @Transactional(readOnly = true)
    public SanPhamResponse getSanPhamById(Long maSanPham) {
        SanPham sanPham = sanPhamRepository.findById(maSanPham).orElseThrow(()-> new AppException(SAN_PHAM_NOT_FOUND));
        return toResponse(sanPham);
    }

    @Transactional
    public SanPhamResponse create(SanPhamRequest request) {
        DanhMuc danhMuc = danhMucRepository.findById(request.getMaDanhMuc())
                .orElseThrow(() -> new AppException(ErrorCode.DANH_MUC_NOT_FOUND));
        SanPham sanPham = SanPham.builder()
                .tenSanPham(request.getTenSanPham())
                .thuongHieu(request.getThuongHieu())
                .moTa(request.getMoTa())
                .tinhTrang(request.getTinhTrang())
                .danhMuc(danhMuc)
                .build();
        SanPham savedSanPham = sanPhamRepository.save(sanPham);
        saveHinhAnhs(savedSanPham, request.getHinhAnh());
        return toResponse(savedSanPham);
    }

    private void saveHinhAnhs(SanPham sanPham, List<String> urls) {
        if (urls == null || urls.isEmpty()) {
            return;
        }
        for (String url : urls) {
            if (url != null && !url.isBlank()) {
                HinhAnh hinhAnh = HinhAnh.builder()
                        .tenAnh(sanPham.getTenSanPham())
                        .duongDan(url)
                        .sanPham(sanPham)
                        .build();
                hinhAnhRepository.save(hinhAnh);
            }
        }
    }

    @Transactional
    public SanPhamResponse update(Long maSanPham, SanPhamRequest request) {
        SanPham sanPham = sanPhamRepository.findById(maSanPham)
                .orElseThrow(() -> new AppException(ErrorCode.SAN_PHAM_NOT_FOUND));
        if (request.getMaDanhMuc() != null) {
            DanhMuc danhMuc = danhMucRepository.findById(request.getMaDanhMuc())
                    .orElseThrow(() -> new AppException(ErrorCode.DANH_MUC_NOT_FOUND));
            sanPham.setDanhMuc(danhMuc);
        }
        sanPham.setTenSanPham(request.getTenSanPham());
        sanPham.setThuongHieu(request.getThuongHieu());
        sanPham.setMoTa(request.getMoTa());
        if (request.getTinhTrang() != null) {
            sanPham.setTinhTrang(request.getTinhTrang());
        }
        SanPham updatedSanPham = sanPhamRepository.save(sanPham);
        if (request.getHinhAnh() != null) {
            hinhAnhRepository.deleteBySanPham_MaSanPham(maSanPham);
            saveHinhAnhs(updatedSanPham, request.getHinhAnh());
        }
        return toResponse(updatedSanPham);
    }

    public void deleteSanPham(Long maSanPham) {
        SanPham sanPham = sanPhamRepository.findById(maSanPham).orElseThrow(()-> new AppException(SAN_PHAM_NOT_FOUND));
        hinhAnhRepository.deleteBySanPham_MaSanPham(maSanPham);
        sanPhamRepository.delete(sanPham);
    }

    private SanPhamResponse toResponse(SanPham sanPham) {
        List<String> hinhAnhStr = new ArrayList<>();
        List<HinhAnh> hinhAnhList = hinhAnhRepository.findBySanPham_MaSanPham(sanPham.getMaSanPham());
        for(HinhAnh hinhAnh : hinhAnhList) {
            hinhAnhStr.add(hinhAnh.getDuongDan());
        }

        return SanPhamResponse.builder()
                .maSanPham(sanPham.getMaSanPham())
                .tenSanPham(sanPham.getTenSanPham())
                .tinhTrang(sanPham.getTinhTrang())
                .thuongHieu(sanPham.getThuongHieu())
                .moTa(sanPham.getMoTa())
                .maDanhMuc(sanPham.getDanhMuc().getMaDanhMuc())
                .tenDanhMuc(sanPham.getDanhMuc().getTenDanhMuc())
                .hinhAnh(hinhAnhStr)
                .build();
    }
}
