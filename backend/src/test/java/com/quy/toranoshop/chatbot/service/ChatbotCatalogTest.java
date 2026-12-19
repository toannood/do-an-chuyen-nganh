package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.quy.toranoshop.auth.service.AuthSessionService;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest;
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
import org.junit.jupiter.api.Test;

class ChatbotCatalogTest {
    private final SanPhamService products = mock(SanPhamService.class);
    private final ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
    private final ChatbotService service = new ChatbotService(
            new ChatIntentClassifier(), mock(AuthSessionService.class), products, variants,
            mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
            mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
            mock(PhuongThucVanChuyenRepository.class));

    ChatbotCatalogTest() {
        when(products.getAllSanPham()).thenReturn(List.of(
                product(1, "Áo polo Classic"), product(2, "Áo polo Basic"), product(3, "Quần short")));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Trắng", "L", 600000), variant(1, "Đen", "M", 200000),
                variant(2, "Đen", "L", 350000), variant(3, "Đen", "30", 250000)));
    }

    @Test
    void comparesActualHighestVariantPrices() {
        String text = reply("Áo polo đắt nhất", null);
        assertTrue(text.contains("600.000đ"), text);
    }

    @Test
    void distinguishesWeightFromBudgetAndPreservesSizeForFollowUp() {
        String text = reply("Áo polo cho người nặng 65kg dưới 400k", null);
        assertTrue(text.contains("Basic"), text);
        String followUp = reply("Cái nào rẻ nhất?", "Áo polo size L");
        assertTrue(followUp.contains("Basic") && !followUp.contains("Classic"), followUp);
    }

    @Test
    void requiresBothItemsToFitCombinedBudgetAndRequestedColorsAndSizes() {
        String request = "Phối áo polo trắng size L với quần short đen size 30 đi chơi dưới ";
        String text = reply(request + "900k", null);
        assertTrue(text.contains("Classic") && text.contains("Quần short"), text);
        for (String query : List.of(request + "800k", request.replace("trắng", "xám") + "900k",
                request.replace("size L", "size XL") + "900k", request.replace("polo", "sơ mi") + "900k")) {
            String result = reply(query, null);
            assertTrue(!result.contains("Classic") && !result.contains("Basic") && !result.contains("Quần short"), result);
        }
    }

    private String reply(String question, String previous) {
        ChatbotRequest request = new ChatbotRequest();
        request.setMessage(question);
        if (previous != null) {
            var turn = new ChatbotRequest.ChatTurn();
            turn.setRole("user");
            turn.setContent(previous);
            request.setHistory(List.of(turn));
        }
        return service.reply(request, null).message();
    }

    private SanPhamResponse product(long id, String name) {
        return SanPhamResponse.builder().maSanPham(id).tenSanPham(name).tenDanhMuc(name)
                .tinhTrang(TinhTrang.DANG_BAN).build();
    }

    private ChiTietSanPhamResponse variant(long id, String color, String size, long price) {
        return ChiTietSanPhamResponse.builder().maSanPham(id).tenMau(color).tenKichThuoc(size)
                .donGia(BigDecimal.valueOf(price)).soLuongTon(5).tinhTrang(TinhTrang.DANG_BAN).build();
    }
}
