package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

import com.quy.toranoshop.auth.service.AuthSessionService;
import com.fasterxml.jackson.databind.ObjectMapper;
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
    void consultsGeminiAndRejectsInventedPricesAndLinks() throws Exception {
        var safeHttp = mock(HttpClient.class);
        var safe = mock(HttpResponse.class);
        when(safeHttp.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(safe);
        when(safe.statusCode()).thenReturn(200);
        String safeBody = new ObjectMapper().writeValueAsString(java.util.Map.of(
                "candidates", List.of(java.util.Map.of("content", java.util.Map.of(
                        "parts", List.of(java.util.Map.of("text", "Bạn có thể sơ vin để trông chỉn chu hơn.")))))));
        when(safe.body()).thenReturn(safeBody);
        var client = new GeminiAdviceClient("dummy", "test", 5, safeHttp);
        var facts = List.of(java.util.Map.<String,Object>of("ten", "Áo polo"));
        String answer = client.consult(ChatRole.PRODUCT, "áo polo đi làm", List.of(), facts, "Giá 299.000đ");
        assertTrue(answer.contains("Bạn có thể sơ vin") && answer.contains("Giá 299.000đ"));

        for (String fabricated : List.of("Mua ngay với giá 999.000đ", "Xem https://example.com")) {
            var badHttp = mock(HttpClient.class);
            var response = mock(HttpResponse.class);
            when(badHttp.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(response);
            when(response.statusCode()).thenReturn(200);
            String responseBody = new ObjectMapper().writeValueAsString(java.util.Map.of(
                    "candidates", List.of(java.util.Map.of("content", java.util.Map.of(
                            "parts", List.of(java.util.Map.of("text", fabricated)))))));
            when(response.body()).thenReturn(responseBody);
            var bad = new GeminiAdviceClient("dummy", "test", 5, badHttp);
            assertThrows(java.io.IOException.class, () ->
                    bad.consult(ChatRole.PRODUCT, "áo polo", List.of(), facts, "verified"));
            verify(badHttp, times(2)).send(any(), any(HttpResponse.BodyHandler.class));
        }
    }

    @Test
    void usesGeminiForCatalogueAndReportsOutfitTimeout() throws Exception {
        var products = mock(SanPhamService.class);
        var variants = mock(ChiTietSanPhamService.class);
        var gemini = mock(GeminiAdviceClient.class);
        var service = new ChatbotService(new ChatIntentClassifier(), mock(AuthSessionService.class),
                products, variants, null, null, null, null, null, null, gemini);
        when(gemini.configured()).thenReturn(true);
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
        when(gemini.consult(eq(ChatRole.PRODUCT), anyString(), anyList(), anyList(), anyString()))
                .thenReturn("Bạn xem bảng dưới đây nhé.\n\nÁo polo — 299.000đ");
        var productReply = service.reply(request, null);
        assertTrue(productReply.message().contains("Bạn xem bảng dưới đây") && productReply.message().contains("299.000đ"), productReply.message());
        verify(gemini).consult(eq(ChatRole.PRODUCT), anyString(), anyList(), anyList(), anyString());

        request.setMessage("Phối áo polo với quần short đi chơi");
        when(gemini.consult(eq(ChatRole.STYLING), anyString(), anyList(), anyList(), anyString()))
                .thenReturn("Bạn có thể sơ vin.\n\nÁo polo 299.000đ và Quần short 199.000đ").thenThrow(new HttpTimeoutException("timeout"));
        var ok = service.reply(request, null);
        assertTrue(ok.message().contains("sơ vin") && ok.message().contains("299.000đ"), productReply.message());
        var timeout = service.reply(request, null);
        assertEquals("Chatbot đang bận, vui lòng thử lại sau", timeout.message());
        assertEquals("mailto:cskh@torano.vn", timeout.contactUrl());
        for (int status : new int[]{403, 429, 503}) {
            org.mockito.Mockito.doThrow(new java.io.IOException("Gemini HTTP " + status)).when(gemini)
                    .consult(eq(ChatRole.STYLING), anyString(), anyList(), anyList(), anyString());
            assertEquals(timeout, service.reply(request, null));
        }
        when(gemini.configured()).thenReturn(false);
        assertEquals(timeout, service.reply(request, null));
    }
}
