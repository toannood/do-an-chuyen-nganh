package com.quy.toranoshop.chitietsanpham.service;

import com.quy.toranoshop.chitietsanpham.dto.ChiTietSPUpdateRq;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamRequest;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.entity.ChiTietSanPham;
import com.quy.toranoshop.chitietsanpham.repository.ChiTietSanPhamRepository;
import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.kichthuoc.entity.KichThuoc;
import com.quy.toranoshop.kichthuoc.repository.KichThuocRepository;
import com.quy.toranoshop.mau.entity.Mau;
import com.quy.toranoshop.mau.repository.MauRepository;
import com.quy.toranoshop.sanpham.entity.SanPham;
import com.quy.toranoshop.sanpham.repository.SanPhamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

import static com.quy.toranoshop.enums.ErrorCode.*;
import static com.quy.toranoshop.enums.TinhTrang.DANG_BAN;
import static com.quy.toranoshop.enums.TinhTrang.NGUNG_KINH_DOANH;

@Service
@RequiredArgsConstructor
@Transactional
public class ChiTietSanPhamService {

    private final ChiTietSanPhamRepository chiTietSanPhamRepository;
    private final SanPhamRepository sanPhamRepository;
    private final KichThuocRepository kichThuocRepository;
    private final MauRepository mauRepository;

    public ChiTietSanPhamResponse getChiTietSanPhambyId(Long maSanPham) {
        ChiTietSanPham chiTietSanPham = chiTietSanPhamRepository.findById(maSanPham).orElseThrow(
                ()-> new AppException(CHI_TIET_SAN_PHAM_NOT_FOUND));
        return toResponse(chiTietSanPham);
    }

    public List<ChiTietSanPhamResponse> getAllChiTietSanPham(){
        return chiTietSanPhamRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ChiTietSanPhamResponse createChiTietSanPham(ChiTietSanPhamRequest request){

        if(request.getSoLuongTon() < 0 || request.getDonGia().compareTo(BigDecimal.ZERO) < 0){
            throw new AppException(INVALID_PRODUCT_DATA);
        }

        SanPham sanPham = sanPhamRepository.findById(request.getMaSanPham()).orElseThrow(()-> new AppException(SAN_PHAM_NOT_FOUND));
        KichThuoc kichThuoc = kichThuocRepository.findById(request.getMaKichThuoc()).orElseThrow(()-> new AppException(KICH_THUOC_NOT_FOUND));
        Mau mau = mauRepository.findById(request.getMaMau()).orElseThrow(()-> new AppException(MAU_NOT_FOUND));

        ChiTietSanPham chiTietSanPham = ChiTietSanPham.builder()
                .sanPham(sanPham)
                .mau(mau)
                .kichThuoc(kichThuoc)
                .soLuongTon(request.getSoLuongTon())
                .donGia(request.getDonGia())
                .tinhTrang(DANG_BAN)
                .build();

        return toResponse(chiTietSanPhamRepository.save(chiTietSanPham));
    }

    public ChiTietSanPhamResponse updateChiTietSanPham(Long id, ChiTietSPUpdateRq request){
        ChiTietSanPham chiTietSanPham = chiTietSanPhamRepository.findById(id).orElseThrow(()-> new AppException(CHI_TIET_SAN_PHAM_NOT_FOUND));

        if(request.getMaSanPham() != null){
            SanPham sanPham = sanPhamRepository.findById(request.getMaSanPham()).orElseThrow(()-> new AppException(SAN_PHAM_NOT_FOUND));
            chiTietSanPham.setSanPham(sanPham);
        }
        if(request.getMaKichThuoc() != null){
            KichThuoc kichThuoc = kichThuocRepository.findById(request.getMaKichThuoc()).orElseThrow(()-> new AppException(KICH_THUOC_NOT_FOUND));
            chiTietSanPham.setKichThuoc(kichThuoc);
        }
        if(request.getMaMau() != null){
            Mau mau = mauRepository.findById(request.getMaMau()).orElseThrow(()-> new AppException(MAU_NOT_FOUND));
            chiTietSanPham.setMau(mau);
        }
        if(request.getSoLuongTon() != null && request.getSoLuongTon() >= 0){
            chiTietSanPham.setSoLuongTon(request.getSoLuongTon());
        }
        if(request.getDonGia() != null && request.getDonGia().compareTo(BigDecimal.ZERO) > 0){
            chiTietSanPham.setDonGia(request.getDonGia());
        }
        if(request.getTinhTrang() != null){
            chiTietSanPham.setTinhTrang(request.getTinhTrang());
        }

        return toResponse(chiTietSanPhamRepository.save(chiTietSanPham));
    }

    public void deleteChiTietSanPham(Long id){
        ChiTietSanPham chiTietSanPham = chiTietSanPhamRepository.findById(id).orElseThrow(()-> new AppException(CHI_TIET_SAN_PHAM_NOT_FOUND));
        chiTietSanPham.setTinhTrang(NGUNG_KINH_DOANH);
        chiTietSanPhamRepository.save(chiTietSanPham);
    }

    public void restoreChiTietSanPham(Long id){
        ChiTietSanPham chiTietSanPham = chiTietSanPhamRepository.findById(id).orElseThrow(()-> new AppException(CHI_TIET_SAN_PHAM_NOT_FOUND));
        chiTietSanPham.setTinhTrang(DANG_BAN);
    }

    private ChiTietSanPhamResponse toResponse(ChiTietSanPham chiTietSanPham){
        return ChiTietSanPhamResponse.builder()
                .id(chiTietSanPham.getId())
                .maSanPham(chiTietSanPham.getSanPham().getMaSanPham())
                .tenSanPham(chiTietSanPham.getSanPham().getTenSanPham())
                .maMau(chiTietSanPham.getMau().getMaMau())
                .tenMau(chiTietSanPham.getMau().getTenMau())
                .maKichThuoc(chiTietSanPham.getKichThuoc().getMaKichThuoc())
                .tenKichThuoc(chiTietSanPham.getKichThuoc().getTenKichThuoc())
                .soLuongTon(chiTietSanPham.getSoLuongTon())
                .donGia(chiTietSanPham.getDonGia())
                .tinhTrang(chiTietSanPham.getTinhTrang())
                .build();
    }
}
