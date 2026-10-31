package com.quy.toranoshop.giohang.service;

import com.quy.toranoshop.chitietgiohang.dto.ChiTietGioHangRequest;
import com.quy.toranoshop.chitietgiohang.dto.ChiTietGioHangResponse;
import com.quy.toranoshop.chitietgiohang.entity.ChiTietGioHang;
import com.quy.toranoshop.chitietgiohang.repository.ChiTietGioHangRepository;
import com.quy.toranoshop.chitietsanpham.entity.ChiTietSanPham;
import com.quy.toranoshop.chitietsanpham.repository.ChiTietSanPhamRepository;
import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.enums.ErrorCode;
import com.quy.toranoshop.giohang.dto.GioHangResponse;
import com.quy.toranoshop.giohang.entity.GioHang;
import com.quy.toranoshop.giohang.repository.GioHangRepository;
import com.quy.toranoshop.hinhanh.entity.HinhAnh;
import com.quy.toranoshop.hinhanh.repository.HinhAnhRepository;
import com.quy.toranoshop.khachhang.entity.KhachHang;
import com.quy.toranoshop.khachhang.repository.KhachHangRepository;
import com.quy.toranoshop.sanpham.entity.SanPham;
import com.quy.toranoshop.taikhoan.entity.TaiKhoan;
import com.quy.toranoshop.taikhoan.repository.TaiKhoanRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class GioHangService {

    private final GioHangRepository gioHangRepository;
    private final ChiTietGioHangRepository chiTietGioHangRepository;
    private final ChiTietSanPhamRepository chiTietSanPhamRepository;
    private final HinhAnhRepository hinhAnhRepository;
    private final KhachHangRepository khachHangRepository;
    private final TaiKhoanRepository taiKhoanRepository;

    // Tìm giỏ hàng theo tài khoản, nếu chưa có thì tạo mới
    @Transactional
    public GioHang getOrCreateGioHangByTaiKhoan(Long maTaiKhoan) {
        // Chưa đăng nhập → không cho dùng giỏ hàng
        if (maTaiKhoan == null) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }

        // Đã có giỏ hàng rồi → trả về luôn, không tạo mới
        var existingByTk = gioHangRepository.findByKhachHang_TaiKhoan_MaTaiKhoan(maTaiKhoan);
        if (existingByTk.isPresent()) {
            return existingByTk.get();
        }

        // Chưa có bản ghi KhachHang → tự tạo từ thông tin TaiKhoan
        KhachHang khachHang = khachHangRepository.findByTaiKhoan_MaTaiKhoan(maTaiKhoan).orElse(null);
        if (khachHang == null) {
            TaiKhoan taiKhoan = taiKhoanRepository.findById(maTaiKhoan)
                    .orElseThrow(() -> new AppException(ErrorCode.TAI_KHOAN_NOT_FOUND));
            khachHang = khachHangRepository.save(KhachHang.builder()
                    .taiKhoan(taiKhoan)
                    .email(taiKhoan.getEmail())
                    .tenKhachHang(taiKhoan.getEmail()) // tạm dùng email làm tên, user cập nhật sau
                    .build());
        }

        // Tạo giỏ hàng mới với tổng tiền ban đầu = 0
        GioHang gioHang = GioHang.builder()
                .khachHang(khachHang)
                .tongTien(BigDecimal.ZERO)
                .build();
        return gioHangRepository.save(gioHang);
    }

    // Lấy toàn bộ nội dung giỏ hàng để hiển thị cho người dùng
    @Transactional
    public GioHangResponse layGioHang(Long maTaiKhoan) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);
        List<ChiTietGioHang> chiTietList = chiTietGioHangRepository.findByGioHang_MaGioHang(gioHang.getMaGioHang());
        return toGioHangResponse(gioHang, chiTietList);
    }

    // Đếm tổng số lượng sản phẩm trong giỏ (dùng để hiển thị badge trên icon giỏ hàng)
    @Transactional
    public Integer demSoLuong(Long maTaiKhoan) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);
        List<ChiTietGioHang> chiTietList = chiTietGioHangRepository.findByGioHang_MaGioHang(gioHang.getMaGioHang());
        int count = 0;
        for (ChiTietGioHang item : chiTietList) {
            count += (item.getSoLuongMua() != null ? item.getSoLuongMua() : 0);
        }
        return count;
    }

    // Thêm sản phẩm vào giỏ hàng (nếu đã có biến thể đó thì cộng thêm số lượng)
    @Transactional
    public GioHangResponse themSanPham(Long maTaiKhoan, ChiTietGioHangRequest request) {
        // Bắt buộc phải có ID biến thể sản phẩm
        if (request.getChiTietSanPhamId() == null) {
            throw new AppException(ErrorCode.CHI_TIET_SAN_PHAM_NOT_FOUND);
        }

        // Nếu không gửi số lượng hoặc số lượng <= 0 thì mặc định thêm 1
        int soLuongThem = (request.getSoLuong() == null || request.getSoLuong() <= 0) ? 1 : request.getSoLuong();

        ChiTietSanPham chiTietSanPham = chiTietSanPhamRepository.findById(request.getChiTietSanPhamId())
                .orElseThrow(() -> new AppException(ErrorCode.CHI_TIET_SAN_PHAM_NOT_FOUND));

        // Kiểm tra tồn kho trước khi thêm
        int tonKho = chiTietSanPham.getSoLuongTon() != null ? chiTietSanPham.getSoLuongTon() : 0;
        if (tonKho <= 0 || soLuongThem > tonKho) {
            throw new AppException(ErrorCode.SO_LUONG_TON_KHONG_DU);
        }

        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);

        // Kiểm tra biến thể này đã có trong giỏ chưa
        ChiTietGioHang item = chiTietGioHangRepository
                .findByGioHang_MaGioHangAndChiTietSanPham_Id(gioHang.getMaGioHang(), chiTietSanPham.getId())
                .orElse(null);

        if (item != null) {
            // Đã có → cộng thêm số lượng, kiểm tra không vượt tồn kho
            int soLuongMoi = item.getSoLuongMua() + soLuongThem;
            if (soLuongMoi > tonKho) {
                throw new AppException(ErrorCode.VUOT_QUA_SO_LUONG_TON);
            }
            item.setSoLuongMua(soLuongMoi);
            chiTietGioHangRepository.save(item);
        } else {
            // Chưa có → tạo dòng mới trong giỏ hàng
            ChiTietGioHang newItem = ChiTietGioHang.builder()
                    .gioHang(gioHang)
                    .chiTietSanPham(chiTietSanPham)
                    .soLuongMua(soLuongThem)
                    .build();
            chiTietGioHangRepository.save(newItem);
        }

        return capNhatTongTienVaTraVe(gioHang);
    }

    // Cập nhật số lượng của một sản phẩm trong giỏ (số lượng = 0 thì tự động xóa)
    @Transactional
    public GioHangResponse capNhatSoLuong(Long maTaiKhoan, Long chiTietGioHangId, Integer soLuongMoi) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);

        ChiTietGioHang item = chiTietGioHangRepository.findById(chiTietGioHangId)
                .orElseThrow(() -> new AppException(ErrorCode.CHI_TIET_GIO_HANG_NOT_FOUND));

        // Bảo mật: chỉ được sửa sản phẩm thuộc giỏ của chính mình
        if (!item.getGioHang().getMaGioHang().equals(gioHang.getMaGioHang())) {
            throw new AppException(ErrorCode.CHI_TIET_GIO_HANG_NOT_FOUND);
        }

        // Số lượng mới <= 0 → tự động xóa sản phẩm khỏi giỏ
        if (soLuongMoi == null || soLuongMoi <= 0) {
            chiTietGioHangRepository.delete(item);
            return capNhatTongTienVaTraVe(gioHang);
        }

        // Kiểm tra không vượt quá tồn kho
        ChiTietSanPham chiTietSanPham = item.getChiTietSanPham();
        int tonKho = chiTietSanPham.getSoLuongTon() != null ? chiTietSanPham.getSoLuongTon() : 0;
        if (soLuongMoi > tonKho) {
            throw new AppException(ErrorCode.VUOT_QUA_SO_LUONG_TON);
        }

        item.setSoLuongMua(soLuongMoi);
        chiTietGioHangRepository.save(item);

        return capNhatTongTienVaTraVe(gioHang);
    }

    // Xóa một sản phẩm khỏi giỏ hàng
    @Transactional
    public GioHangResponse xoaSanPham(Long maTaiKhoan, Long chiTietGioHangId) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);

        ChiTietGioHang item = chiTietGioHangRepository.findById(chiTietGioHangId)
                .orElseThrow(() -> new AppException(ErrorCode.CHI_TIET_GIO_HANG_NOT_FOUND));

        // Bảo mật: chỉ được xóa sản phẩm thuộc giỏ của chính mình
        if (!item.getGioHang().getMaGioHang().equals(gioHang.getMaGioHang())) {
            throw new AppException(ErrorCode.CHI_TIET_GIO_HANG_NOT_FOUND);
        }

        chiTietGioHangRepository.delete(item);
        return capNhatTongTienVaTraVe(gioHang);
    }

    // Xóa nhiều sản phẩm đã chọn (dùng 1 câu SQL xóa tất cả thay vì lặp từng cái)
    @Transactional
    public GioHangResponse xoaCacMucDaChon(Long maTaiKhoan, List<Long> itemIds) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);
        if (itemIds != null && !itemIds.isEmpty()) {
            chiTietGioHangRepository.deleteByIdInAndGioHang_MaGioHang(itemIds, gioHang.getMaGioHang());
        }
        return capNhatTongTienVaTraVe(gioHang);
    }

    // Xóa toàn bộ sản phẩm trong giỏ hàng, đặt lại tổng tiền về 0
    @Transactional
    public GioHangResponse xoaToanBoGio(Long maTaiKhoan) {
        GioHang gioHang = getOrCreateGioHangByTaiKhoan(maTaiKhoan);
        chiTietGioHangRepository.deleteByGioHang_MaGioHang(gioHang.getMaGioHang());
        gioHang.setTongTien(BigDecimal.ZERO);
        gioHangRepository.save(gioHang);
        return toGioHangResponse(gioHang, Collections.emptyList());
    }

    // Tính lại tổng tiền giỏ hàng sau mỗi thao tác rồi trả kết quả về cho controller
    private GioHangResponse capNhatTongTienVaTraVe(GioHang gioHang) {
        List<ChiTietGioHang> chiTietList = chiTietGioHangRepository.findByGioHang_MaGioHang(gioHang.getMaGioHang());
        BigDecimal tongTien = BigDecimal.ZERO;
        for (ChiTietGioHang item : chiTietList) {
            BigDecimal gia = item.getChiTietSanPham().getDonGia() != null
                    ? item.getChiTietSanPham().getDonGia()
                    : BigDecimal.ZERO;
            int qty = item.getSoLuongMua() != null ? item.getSoLuongMua() : 1;
            tongTien = tongTien.add(gia.multiply(BigDecimal.valueOf(qty)));
        }
        gioHang.setTongTien(tongTien);
        gioHangRepository.save(gioHang);
        return toGioHangResponse(gioHang, chiTietList);
    }

    // Chuyển dữ liệu thô từ DB sang dạng JSON gửi về cho frontend
    private GioHangResponse toGioHangResponse(GioHang gioHang, List<ChiTietGioHang> chiTietList) {
        List<ChiTietGioHangResponse> itemResponses = new ArrayList<>();
        int tongSoLuong = 0;
        BigDecimal tongTien = BigDecimal.ZERO;

        for (ChiTietGioHang item : chiTietList) {
            ChiTietSanPham ct = item.getChiTietSanPham();
            SanPham sp = ct.getSanPham();

            // Lấy ảnh đầu tiên của sản phẩm để hiển thị thumbnail
            String hinhAnh = null;
            if (sp != null) {
                List<HinhAnh> hinhAnhs = hinhAnhRepository.findBySanPham_MaSanPham(sp.getMaSanPham());
                if (!hinhAnhs.isEmpty()) {
                    hinhAnh = hinhAnhs.get(0).getDuongDan();
                }
            }

            BigDecimal donGia = ct.getDonGia() != null ? ct.getDonGia() : BigDecimal.ZERO;
            int soLuong = item.getSoLuongMua() != null ? item.getSoLuongMua() : 1;
            BigDecimal thanhTien = donGia.multiply(BigDecimal.valueOf(soLuong));

            tongSoLuong += soLuong;
            tongTien = tongTien.add(thanhTien);

            itemResponses.add(ChiTietGioHangResponse.builder()
                    .id(item.getId())
                    .chiTietSanPhamId(ct.getId())
                    .maSanPham(sp != null ? sp.getMaSanPham() : null)
                    .maSp(sp != null ? ("SP-" + sp.getMaSanPham()) : "SP")
                    .tenSp(sp != null ? sp.getTenSanPham() : "")
                    .hinhAnh(hinhAnh)
                    .mauSac(ct.getMau() != null ? ct.getMau().getTenMau() : null)
                    .mauSacHex(null)
                    .kichThuoc(ct.getKichThuoc() != null ? ct.getKichThuoc().getTenKichThuoc() : null)
                    .donGia(donGia)
                    .soLuong(soLuong)
                    .tonKho(ct.getSoLuongTon() != null ? ct.getSoLuongTon() : 0)
                    .thanhTien(thanhTien)
                    .selected(true)
                    .build());
        }

        return GioHangResponse.builder()
                .maGioHang(gioHang.getMaGioHang())
                .maKhachHang(gioHang.getKhachHang() != null ? gioHang.getKhachHang().getMaKhachHang() : null)
                .tongTien(tongTien)
                .tongSoLuong(tongSoLuong)
                .items(itemResponses)
                .build();
    }
}
