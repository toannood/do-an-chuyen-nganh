package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest;
import com.quy.toranoshop.chatbot.model.ChatRole;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.service.ChiTietSanPhamService;
import com.quy.toranoshop.enums.TinhTrang;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.sanpham.service.SanPhamService;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.http.*;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.Flow;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

class ChatbotGroundingTest {
    private final HttpClient http = mock(HttpClient.class);
    private final GeminiAdviceClient client = new GeminiAdviceClient("test-key", "test-model", 4, http);
    private final ChatbotService service;

    @SuppressWarnings("unchecked")
    ChatbotGroundingTest() {
        var products = mock(SanPhamService.class);
        var variants = mock(ChiTietSanPhamService.class);
        when(products.getAllSanPham()).thenReturn(List.of(SanPhamResponse.builder()
                        .maSanPham(42L).tenSanPham("Áo polo Classic").tenDanhMuc("Áo").tinhTrang(TinhTrang.DANG_BAN).build(),
                SanPhamResponse.builder().maSanPham(43L).tenSanPham("Quần kaki Classic")
                        .tenDanhMuc("Quần").tinhTrang(TinhTrang.DANG_BAN).build()));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(ChiTietSanPhamResponse.builder()
                .maSanPham(42L).tenMau("Đen").tenKichThuoc("M").donGia(BigDecimal.valueOf(320000))
                .soLuongTon(5).tinhTrang(TinhTrang.DANG_BAN).build(),
                ChiTietSanPhamResponse.builder().maSanPham(43L).tenMau("Xám").tenKichThuoc("M")
                        .donGia(BigDecimal.valueOf(410000)).soLuongTon(3).tinhTrang(TinhTrang.DANG_BAN).build()));
        service = new ChatbotService(new ChatIntentClassifier(), null, products, variants, null, null,
                null, null, null, null, client);
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> response(String part) {
        HttpResponse<String> result = mock(HttpResponse.class);
        when(result.statusCode()).thenReturn(200);
        when(result.body()).thenReturn("{\"candidates\":[{\"content\":{\"parts\":[" + part + "]}}]}");
        return result;
    }

    private ChatbotRequest.ChatTurn turn(String role, String text) {
        var turn = new ChatbotRequest.ChatTurn();
        turn.setRole(role);
        turn.setContent(text);
        return turn;
    }

    private ChatbotRequest question(String text) {
        var req = new ChatbotRequest();
        req.setMessage(text);
        req.setHistory(List.of(turn("assistant", "Đơn #OW1-000019 đã thanh toán"),
                turn("user", "Tôi thích mặc gọn gàng")));
        return req;
    }

    @Test
    @SuppressWarnings("unchecked")
    void productQuestionSendsPublicContextAndUsesGeneratedAdvice() throws Exception {
        var result = response("{\"text\":\"Bạn thử sơ vin nhé.\"}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(result);
        var reply = service.reply(question("Áo polo đen size M dưới 400k"), "private-token");
        assertTrue(reply.message().contains("Bạn thử sơ vin nhé."));
        assertTrue(reply.message().contains("320.000đ") && reply.message().contains("/san-pham/42"));
        var captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(http).send(captor.capture(), any(HttpResponse.BodyHandler.class));
        HttpRequest sent = captor.getValue();
        assertEquals("test-key", sent.headers().firstValue("x-goog-api-key").orElseThrow());
        var buffer = new java.io.ByteArrayOutputStream();
        sent.bodyPublisher().orElseThrow().subscribe(new Flow.Subscriber<ByteBuffer>() {
            public void onSubscribe(Flow.Subscription s) { s.request(Long.MAX_VALUE); }
            public void onNext(ByteBuffer b) { while (b.hasRemaining()) buffer.write(b.get()); }
            public void onError(Throwable error) { fail(error); }
            public void onComplete() {}
        });
        String body = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(new ObjectMapper().readTree(body).has("systemInstruction"));
        assertTrue(body.contains("gọn gàng") && body.contains("400k") && body.contains("320000"));
        assertFalse(body.contains("OW1") || body.contains("private-token") || body.contains("test-key"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void callsOnlyAllowlistedPublicToolsForUnfamiliarPhrasing() throws Exception {
        var plan = response("""
                {"functionCall":{"name":"catalogue","args":{"query":"áo polo đen size M"}}}
                """);
        var result = response("{\"text\":\"Bạn thử sơ vin nhé.\"}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(plan, result);
        var reply = service.reply(question("Looking for a dark collared tee"), null);
        assertEquals(ChatRole.PRODUCT, reply.role());
        assertTrue(reply.message().contains("/san-pham/42"));
        var unknown = response("{\"functionCall\":{\"name\":\"getOrders\",\"args\":{\"query\":\"all\"}}}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(unknown);
        assertTrue(client.plan("test", List.of()).isEmpty());
    }

    @Test
    @SuppressWarnings("unchecked")
    void keepsSharedContextAcrossRelatedProductAndStylingClauses() throws Exception {
        var result = response("{\"text\":\"Bạn chọn hai tông trung tính để giữ vẻ chỉn chu trong buổi tiệc nhé.\"}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(result);
        String questionText = "Tôi sắp gặp đối tác mới trong buổi tiệc của công ty. Gợi ý trang phục lịch sự, "
                + "màu trung tính và phối áo với quần dưới 900.000 đồng.";

        var reply = service.reply(question(questionText), null);

        assertEquals(ChatRole.STYLING, reply.role());
        assertTrue(reply.message().contains("Bạn chọn hai tông trung tính"));
        assertTrue(reply.message().contains("Áo polo Classic") && reply.message().contains("Quần kaki Classic"));
        assertTrue(reply.message().contains("Màu: Đen") && reply.message().contains("Màu: Xám"));
        assertFalse(reply.message().contains("Bạn dự định mặc đi đâu"));
        var captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(http).send(captor.capture(), any(HttpResponse.BodyHandler.class));
        var body = new java.io.ByteArrayOutputStream();
        captor.getValue().bodyPublisher().orElseThrow().subscribe(new Flow.Subscriber<ByteBuffer>() {
            public void onSubscribe(Flow.Subscription s) { s.request(Long.MAX_VALUE); }
            public void onNext(ByteBuffer b) { while (b.hasRemaining()) body.write(b.get()); }
            public void onError(Throwable error) { fail(error); }
            public void onComplete() {}
        });
        String payload = body.toString(StandardCharsets.UTF_8);
        assertTrue(payload.contains("gặp đối tác") && payload.contains("buổi tiệc") && payload.contains("900.000"));
    }

    @Test
    @SuppressWarnings("unchecked")
    void rejectsUnmentionedOccasionsAndUnsupportedProductClaims() throws Exception {
        var unsafe = response(new ObjectMapper().writeValueAsString(java.util.Map.of(
                "text", "Bạn có thể chọn mẫu áo polo thoáng mát để đi làm.")));
        var verified = response(new ObjectMapper().writeValueAsString(java.util.Map.of(
                "text", "Bạn hãy xem các lựa chọn phù hợp trong bảng bên dưới.")));
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(unsafe, verified);
        String result = client.consult(ChatRole.STYLING, "Sắp gặp khách hàng lần đầu", List.of(),
                List.of(java.util.Map.of("ten", "Áo polo Classic")), "verified catalogue");
        assertFalse(result.contains("thoáng mát") || result.contains("đi làm"));
        assertTrue(result.contains("Bạn hãy xem") && result.contains("verified catalogue"));
        verify(http, times(2)).send(any(), any(HttpResponse.BodyHandler.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void emptyGeminiResponsesShowOnlyBusyAndSupport() throws Exception {
        var empty = response("{}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(empty);
        var reply = service.reply(question("Tìm áo polo"), null);
        assertEquals("Chatbot đang bận, vui lòng thử lại sau", reply.message());
        assertEquals("mailto:cskh@torano.vn", reply.contactUrl());
        assertThrows(IOException.class, () -> client.plan("Tìm áo", List.of()));
    }

    @Test
    @SuppressWarnings("unchecked")
    void rejectsFabricationAndMakesTimeoutVisible() throws Exception {
        var fabricated = response("{\"text\":\"Hàng mới giá 100đ tại /san-pham/777\"}");
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenReturn(fabricated);
        assertThrows(IOException.class, () -> client.consult(ChatRole.PRODUCT, "áo", List.of(), List.of(), ""));
        when(http.send(any(), any(HttpResponse.BodyHandler.class))).thenThrow(new HttpTimeoutException("timeout"));
        var reply = service.reply(question("Tìm áo polo"), null);
        assertEquals("Chatbot đang bận, vui lòng thử lại sau", reply.message());
        assertEquals("mailto:cskh@torano.vn", reply.contactUrl());
    }
}
