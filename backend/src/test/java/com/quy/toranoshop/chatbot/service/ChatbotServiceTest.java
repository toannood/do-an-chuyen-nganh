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

    @Test
    void givesFriendlySizeAdviceWithBodyMeasurements() {
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), mock(AuthSessionService.class),
                mock(SanPhamService.class), mock(ChiTietSanPhamService.class),
                mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("t m71 50kg thì áo size j");

        ChatbotResponse response = service.reply(request, null);

        assertEquals("PRODUCT", response.role().name());
        assertTrue(response.message().contains("size S"));
        assertTrue(response.message().contains("dòng áo nào"));
    }

    @Test
    void answersExchangePolicyFriendlyAndClearly() {
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), mock(AuthSessionService.class),
                mock(SanPhamService.class), mock(ChiTietSanPhamService.class),
                mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage("Chính sách đổi trả hàng của shop như thế nào?");

        ChatbotResponse response = service.reply(request, null);

        assertEquals("ORDER", response.role().name());
        assertTrue(response.message().contains("7 ngày"));
    }

    @Test
    void asksClarifyingQuestionsWhenStylingOrProductRequestIsVague() {
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), mock(AuthSessionService.class),
                mock(SanPhamService.class), mock(ChiTietSanPhamService.class),
                mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));

        ChatbotRequest stylingRequest = new ChatbotRequest();
        stylingRequest.setMessage("phối đồ giúp mình");
        ChatbotResponse stylingReply = service.reply(stylingRequest, null);
        assertEquals("STYLING", stylingReply.role().name());
        assertTrue(stylingReply.message().contains("mặc đi đâu"));

        ChatbotRequest occasionOnlyStyling = new ChatbotRequest();
        occasionOnlyStyling.setMessage("tìm cho t bộ quần áo đi chơi");
        ChatbotResponse occasionOnlyReply = service.reply(occasionOnlyStyling, null);
        assertEquals("STYLING", occasionOnlyReply.role().name());
        assertTrue(occasionOnlyReply.message().contains("phong cách"));
        assertTrue(!occasionOnlyReply.message().contains("("));

        ChatbotRequest productRequest = new ChatbotRequest();
        productRequest.setMessage("tìm đồ cho mình");
        ChatbotResponse productReply = service.reply(productRequest, null);
        assertEquals("PRODUCT", productReply.role().name());
        assertTrue(productReply.message().contains("loại trang phục"));
        assertTrue(!productReply.message().contains("("));
    }

    @Test
    void givesConciseProductSummaryUnlessCustomerAsksForDetails() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        SanPhamService products = mock(SanPhamService.class);
        ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                products, variants, mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        when(products.getAllSanPham()).thenReturn(List.of(
                SanPhamResponse.builder().maSanPham(1L).tenSanPham("Áo polo HSTP904").tenDanhMuc("Áo Polo").moTa("Chất liệu Smart Fabric").tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(29L).tenSanPham("Short khaki HSBK800").tenDanhMuc("Quần Shorts").tinhTrang(TinhTrang.DANG_BAN).build()
        ));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                ChiTietSanPhamResponse.builder().maSanPham(1L).tenMau("Trắng").tenKichThuoc("M").donGia(new BigDecimal("449000")).soLuongTon(10).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(29L).tenMau("Be").tenKichThuoc("30").donGia(new BigDecimal("490000")).soLuongTon(15).tinhTrang(TinhTrang.DANG_BAN).build()
        ));

        ChatbotRequest stylingReq = new ChatbotRequest();
        stylingReq.setMessage("bộ quần áo đi chơi biển năng động với quần short");
        ChatbotResponse stylingRes = service.reply(stylingReq, null);

        assertTrue(stylingRes.message().contains("Áo polo HSTP904 — 449.000đ · Còn hàng"));
        assertTrue(stylingRes.message().contains("Short khaki HSBK800 — 490.000đ · Còn hàng"));
        assertTrue(stylingRes.message().contains("/san-pham/1"));
        assertTrue(!stylingRes.message().contains("Màu:"));
        assertTrue(!stylingRes.message().contains("Size:"));
    }

    @Test
    void filtersByColorAndPriceAndHandlesMultiTurnDetails() {
        AuthSessionService sessions = mock(AuthSessionService.class);
        SanPhamService products = mock(SanPhamService.class);
        ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
        ChatbotService service = new ChatbotService(
                new ChatIntentClassifier(), sessions,
                products, variants, mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
                mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
                mock(PhuongThucVanChuyenRepository.class));
        when(sessions.findAccount(null)).thenReturn(Optional.empty());
        when(products.getAllSanPham()).thenReturn(List.of(
                SanPhamResponse.builder().maSanPham(1L).tenSanPham("Áo polo HSTP904").tenDanhMuc("Áo Polo").moTa("Smart Fabric").tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(3L).tenSanPham("Áo polo HSTP305").tenDanhMuc("Áo Polo").moTa("IceMax").tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(9L).tenSanPham("Áo Tshirt active HSTS902").tenDanhMuc("Áo Thun").tinhTrang(TinhTrang.DANG_BAN).build()
        ));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                ChiTietSanPhamResponse.builder().maSanPham(1L).tenMau("Đen").tenKichThuoc("M").donGia(new BigDecimal("449000")).soLuongTon(10).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(3L).tenMau("Trắng").tenKichThuoc("L").donGia(new BigDecimal("650000")).soLuongTon(5).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(9L).tenMau("Xám").tenKichThuoc("M").donGia(new BigDecimal("350000")).soLuongTon(8).tinhTrang(TinhTrang.DANG_BAN).build()
        ));

        // 1. Tìm áo thun ("Áo Tshirt" trong DB)
        ChatbotRequest tshirtReq = new ChatbotRequest();
        tshirtReq.setMessage("tìm áo thun");
        ChatbotResponse tshirtRes = service.reply(tshirtReq, null);
        assertTrue(tshirtRes.message().contains("HSTS902"));
        assertTrue(!tshirtRes.message().contains("HSTP904"));

        // 2. Lọc áo polo dưới 500k
        ChatbotRequest budgetReq = new ChatbotRequest();
        budgetReq.setMessage("tìm áo polo dưới 500k");
        ChatbotResponse budgetRes = service.reply(budgetReq, null);
        assertTrue(budgetRes.message().contains("HSTP904"));
        assertTrue(!budgetRes.message().contains("HSTP305"));

        // 3. Hỏi chi tiết ở lượt tiếp theo dựa vào câu trả lời của bot
        ChatbotRequest.ChatTurn userTurn = new ChatbotRequest.ChatTurn();
        userTurn.setRole("user");
        userTurn.setContent("tìm áo polo dưới 500k");
        ChatbotRequest.ChatTurn botTurn = new ChatbotRequest.ChatTurn();
        botTurn.setRole("assistant");
        botTurn.setContent(budgetRes.message());
        ChatbotRequest detailReq = new ChatbotRequest();
        detailReq.setMessage("mẫu này còn màu gì và size nào?");
        detailReq.setHistory(List.of(userTurn, botTurn));
        ChatbotResponse detailRes = service.reply(detailReq, null);
        assertTrue(detailRes.message().contains("Màu Đen"));
        assertTrue(detailRes.message().contains("size M"));
        assertTrue(detailRes.message().contains("tồn 10"));
    }
}
