package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.quy.toranoshop.auth.service.AuthSessionService;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest;
import com.quy.toranoshop.chatbot.dto.ChatbotResponse;
import com.quy.toranoshop.chitietkhuyenmai.repository.ChiTietKhuyenMaiRepository;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.service.ChiTietSanPhamService;
import com.quy.toranoshop.donhang.service.DonHangService;
import com.quy.toranoshop.khuyenmai.repository.KhuyenMaiRepository;
import com.quy.toranoshop.phuongthucthanhtoan.repository.PhuongThucThanhToanRepository;
import com.quy.toranoshop.phuongthucvanchuyen.repository.PhuongThucVanChuyenRepository;
import com.quy.toranoshop.sanpham.service.SanPhamService;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.enums.TinhTrang;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class ChatbotServiceTest {

    @Test
    void answersProductPriceAndStockDirectlyFromCatalogFacts() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        SanPhamService products = mock(SanPhamService.class);
        ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                products, variants, mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        when(products.getAllSanPham()).thenReturn(List.of(SanPhamResponse.builder()
                .maSanPham(7L).tenSanPham("Áo polo Torano").tenDanhMuc("Áo Polo")
                .tinhTrang(TinhTrang.DANG_BAN).build()));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(ChiTietSanPhamResponse.builder()
                .maSanPham(7L).tenMau("Đen").tenKichThuoc("M").donGia(new BigDecimal("449000"))
                .giaGoc(new BigDecimal("499000")).soLuongTon(12).phanTramGiam(BigDecimal.ZERO)
                .tinhTrang(TinhTrang.DANG_BAN).build()));
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("Áo polo Torano giá bao nhiêu và còn hàng không?");

        ChatbotResponse response = service.reply(request, null);

        assertTrue(response.message().contains("449.000đ"));
        assertTrue(response.message().contains("tồn 12"));
    }

    @Test
    void answersCheapestFollowUpUsingTheProductFromConversationContext() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        SanPhamService products = mock(SanPhamService.class);
        ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                products, variants, mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        when(products.getAllSanPham()).thenReturn(List.of(SanPhamResponse.builder()
                .maSanPham(12L).tenSanPham("Áo sơ mi Office Classic").tenDanhMuc("Áo sơ mi")
                .tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(13L).tenSanPham("Quần âu giá tốt")
                        .tenDanhMuc("Quần Âu").tinhTrang(TinhTrang.DANG_BAN).build()));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                ChiTietSanPhamResponse.builder().maSanPham(12L).tenMau("Trắng").tenKichThuoc("M")
                        .donGia(new BigDecimal("499000")).soLuongTon(4).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(12L).tenMau("Xanh nhạt").tenKichThuoc("L")
                        .donGia(new BigDecimal("449000")).soLuongTon(2).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(13L).tenMau("Đen").tenKichThuoc("M")
                        .donGia(new BigDecimal("299000")).soLuongTon(8).tinhTrang(TinhTrang.DANG_BAN).build()));
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("tìm cho t 1 cái áo rẻ nhất");
        ChatbotRequest.ChatTurn previousQuestion = new ChatbotRequest.ChatTurn();
        previousQuestion.setRole("user");
        previousQuestion.setContent("Áo sơ mi Office Classic giá bao nhiêu?");
        request.setHistory(List.of(previousQuestion));

        ChatbotResponse response = service.reply(request, null);

        assertTrue(response.message().contains("Office Classic"));
        assertTrue(response.message().contains("449.000đ"));
        assertTrue(response.message().contains("Xanh nhạt"));
        assertTrue(!response.message().contains("499.000đ"));
        assertTrue(!response.message().contains("Quần âu"));
    }

    @Test
    void asksCustomerToSignInBeforeLookingUpPersonalOrders() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        DonHangService orders = mock(DonHangService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                mock(SanPhamService.class), mock(ChiTietSanPhamService.class),
                mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class), orders,
                mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("Tra cứu trạng thái đơn hàng của tôi");

        ChatbotResponse response = service.reply(request, null);

        assertEquals("ORDER", response.role().name());
        assertTrue(response.loginRequired());
        verify(orders, never()).layLichSuDonHangCuaTaiKhoan(org.mockito.ArgumentMatchers.anyLong());
    }

    @Test
    void givesGeneralOrderTrackingGuidanceWithoutTreatingItAsPrivateLookup() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        DonHangService orders = mock(DonHangService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                mock(SanPhamService.class), mock(ChiTietSanPhamService.class),
                mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class), orders,
                mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        ChatbotRequest request = new ChatbotRequest();
        for (String question : List.of("Cách theo dõi đơn hàng", "Torano có hỗ trợ theo dõi đơn hàng không?")) {
            request.setMessage(question);
            ChatbotResponse response = service.reply(request, null);
            assertTrue(response.message().contains("Đăng nhập tài khoản"));
            assertTrue(!response.loginRequired());
        }
        verify(orders, never()).layLichSuDonHangCuaTaiKhoan(org.mockito.ArgumentMatchers.anyLong());
    }
}
