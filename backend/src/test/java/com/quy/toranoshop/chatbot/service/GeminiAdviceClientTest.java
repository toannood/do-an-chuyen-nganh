package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.quy.toranoshop.auth.service.AuthSessionService;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest;
import com.quy.toranoshop.chatbot.model.ChatRole;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.service.ChiTietSanPhamService;
import com.quy.toranoshop.enums.TinhTrang;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.sanpham.service.SanPhamService;
import java.math.BigDecimal;
import java.net.http.HttpClient;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.util.List;
import org.junit.jupiter.api.Test;

class GeminiAdviceClientTest {
    @Test
    @SuppressWarnings("unchecked")
    void readsAdviceAndRejectsFabricatedPricesAndLinks() throws Exception {
        HttpClient http = mock(HttpClient.class);
        HttpResponse<String> response = mock(HttpResponse.class);
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(response);
        when(response.statusCode()).thenReturn(200);
        when(response.body()).thenReturn(
                "{\"outputs\":[{\"type\":\"text\",\"text\":\"Bạn có thể sơ vin để trông chỉn chu hơn.\"}]}",
                "{\"output_text\":\"Mua ngay với giá 999.000đ\"}",
                "{\"output_text\":\"Xem https://example.com\"}");
        var client = new GeminiAdviceClient("dummy", "test", 5, http);
        var names = List.of("Áo polo");
        assertTrue(client.advice(ChatRole.PRODUCT, "đi làm", names).contains("sơ vin"));
        assertEquals("", client.advice(ChatRole.PRODUCT, "đi làm", names));
        assertEquals("", client.advice(ChatRole.PRODUCT, "đi làm", names));
    }

    @Test
    void skipsGeminiForCatalogueAndKeepsOutfitOnTimeout() throws Exception {
        var products = mock(SanPhamService.class);
        var variants = mock(ChiTietSanPhamService.class);
        var gemini = mock(GeminiAdviceClient.class);
        var service = new ChatbotService(new ChatIntentClassifier(), mock(AuthSessionService.class),
                products, variants, null, null, null, null, null, null, gemini);
        when(products.getAllSanPham()).thenReturn(List.of(SanPhamResponse.builder()
                .maSanPham(1L).tenSanPham("Áo polo").tenDanhMuc("Áo").tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(2L).tenSanPham("Quần short").tenDanhMuc("Quần")
                        .tinhTrang(TinhTrang.DANG_BAN).build()));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(ChiTietSanPhamResponse.builder()
                .maSanPham(1L).tenMau("Đen").tenKichThuoc("L").donGia(BigDecimal.valueOf(299000))
                .soLuongTon(2).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(2L).tenMau("Đen").tenKichThuoc("30")
                        .donGia(BigDecimal.valueOf(199000)).soLuongTon(2).tinhTrang(TinhTrang.DANG_BAN).build()));
        var history = new ChatbotRequest.ChatTurn();
        history.setRole("assistant");
        history.setContent("Đơn #OW1-000019 đã thanh toán");
        var request = new ChatbotRequest();
        request.setHistory(List.of(history));
        request.setMessage("Tư vấn áo polo đang bán");
        assertTrue(service.reply(request, null).message().contains("299.000đ"));
        verifyNoInteractions(gemini);
        request.setMessage("Phối áo polo với quần short đi chơi");
        when(gemini.advice(eq(ChatRole.STYLING), anyString(), any()))
                .thenReturn("Bạn có thể sơ vin.").thenThrow(new HttpTimeoutException("timeout"));
        var ok = service.reply(request, null);
        verify(gemini).advice(eq(ChatRole.STYLING), anyString(), eq(List.of("Áo polo", "Quần short")));
        assertTrue(ok.message().contains("sơ vin") && ok.message().contains("299.000đ"));
        var fallback = service.reply(request, null);
        assertTrue(fallback.message().contains("Áo polo") && fallback.message().contains("Quần short"));
        assertFalse(fallback.message().contains("sơ vin"));
    }
}
