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
import com.quy.toranoshop.giamgia.entity.GiamGia;
import com.quy.toranoshop.giamgia.repository.GiamGiaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChatbotCatalogTest {
    private final SanPhamService products = mock(SanPhamService.class);
    private final ChiTietSanPhamService variants = mock(ChiTietSanPhamService.class);
    private final GiamGiaRepository vouchers = mock(GiamGiaRepository.class);
    private final ChatbotService service = new ChatbotService(
            new ChatIntentClassifier(), mock(AuthSessionService.class), products, variants,
            mock(ChiTietKhuyenMaiRepository.class), mock(KhuyenMaiRepository.class),
            mock(DonHangService.class), mock(PhuongThucThanhToanRepository.class),
            mock(PhuongThucVanChuyenRepository.class), vouchers, CatalogueTestClient.configured());

    ChatbotCatalogTest() {
        when(products.getAllSanPham()).thenReturn(List.of(
                product(1, "Áo polo Classic"), product(2, "Áo polo Basic"), product(3, "Quần short")));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Trắng", "L", 600000), variant(1, "Đen", "M", 200000),
                variant(2, "Đen", "L", 350000), variant(3, "Đen", "30", 250000)));
    }

    @Test
    void searchesColorsOnInStockVariantsAndDisplaysTheirActualShades() {
        var unavailable = variant(2, "Nâu", "L", 200000);
        unavailable.setSoLuongTon(0);
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Nâu nhạt", "M", 520000), variant(1, "Đen", "M", 150000),
                variant(2, "Trắng", "L", 350000), unavailable, variant(3, "Nâu", "30", 250000)));
        for (String query : List.of("có áo nào màu nâu kh", "Có áo nào màu nâu không?", "ao nau")) {
            String text = reply(query, null);
            assertTrue(text.contains("Classic") && text.contains("Nâu nhạt") && text.contains("520.000đ")
                    && !text.contains("Basic") && !text.contains("short") && !text.contains("Đen"), text);
        }
        assertTrue(reply("Áo màu nâu dưới 400k", null).contains("chưa tìm thấy"));
        assertTrue(reply("Áo nâu size L", null).contains("chưa tìm thấy"));
        assertTrue(reply("Áo màu trắng", null).contains("Basic"));
        assertTrue(reply("Áo màu đen", null).contains("Classic"));
    }

    @Test
    void showsVerifiedCatalogueCardsWithSuccessfulConsultation() {
        String answer = reply("Áo polo màu đen size M", null);
        assertTrue(answer.contains("Áo polo Classic") && answer.contains("200.000đ")
                && answer.contains("/san-pham/1"), answer);
        assertTrue(!answer.contains("Dạ mình lọc được") && !answer.contains("Bạn muốn xem chi tiết"), answer);
    }

    @Test
    void ranksAllShirtsBySellingPriceAndKeepsTiesUnlessCountIsSpecified() {
        when(products.getAllSanPham()).thenReturn(List.of(product(1, "Áo polo"),
                product(2, "Áo khoác GWCP303"), product(3, "Áo khoác GWCF303"), product(4, "Quần jean")));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Đen", "M", 359200), variant(2, "Đen", "S", 900000),
                variant(2, "Đen", "M", 1399000), variant(3, "Xám", "M", 1399000),
                variant(4, "Đen", "30", 2000000)));
        for (String query : List.of("áo nào có giá trị lớn nhất trong cửa hàng",
                "ao gia lon nhat", "Áo có giá cao nhất", "Áo đắt nhất")) {
            String answer = reply(query, "Áo polo dưới 400k");
            assertTrue(answer.contains("GWCP303") && answer.contains("GWCF303")
                    && answer.contains("1.399.000đ") && !answer.contains("polo") && !answer.contains("Quần jean"), answer);
        }
        assertTrue(reply("1 áo có giá trị lớn nhất", null).split("/san-pham/").length == 2);
        assertTrue(reply("Áo nào có giá trị nhỏ nhất trong cửa hàng", null).contains("359.200đ"));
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

    @Test
    void clarifiesBestThenComparesOnlyTwoMatchingShirts() {
        String first = "so sánh cho t 2 sản phẩm tốt nhất";
        String question = reply(first, null);
        assertTrue(question.contains("ngân sách") && !question.contains("/san-pham/"), question);
        when(products.getAllSanPham()).thenReturn(List.of(product(1, "Áo polo Classic"),
                product(2, "Áo polo Basic"), product(3, "Quần short"), product(4, "Áo sơ mi"),
                product(5, "Áo khoác")));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Đen", "M", 359200), variant(2, "Đen", "L", 359200),
                variant(3, "Đen", "30", 100000), variant(4, "Trắng", "S", 467500),
                variant(5, "Xám", "L", 500000)));
        String followUp = "2 sản phẩm áo giá dưới 500k";
        String answer = reply(followUp, first);
        assertTrue(answer.contains("Classic") && answer.contains("Basic")
                && !answer.contains("short") && !answer.contains("sơ mi") && !answer.contains("khoác"), answer);
        String standalone = reply(followUp, null);
        assertTrue(standalone.split("/san-pham/").length == 3 && !standalone.contains("so sánh"), standalone);
        String strict = reply("4 áo dưới 500k", null);
        assertTrue(strict.split("/san-pham/").length == 4 && !strict.contains("khoác"), strict);
    }

    @Test
    void comparesPricesAndDoesNotFillMissingSlotsWithNonMatches() {
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Đen", "M", 150000), variant(1, "Trắng", "L", 600000),
                variant(2, "Đen", "L", 350000), variant(3, "Đen", "30", 250000)));
        String answer = reply("so sánh hai áo polo dưới 500k", null);
        assertTrue(answer.contains("150.000đ") && answer.contains("size M") && answer.contains("size L")
                && !answer.contains("Trắng"), answer);
        String one = reply("so sánh 2 áo dưới 300k", null);
        assertTrue(one.contains("Classic") && !one.contains("Basic"), one);
        String ranked = reply("2 áo rẻ nhất", null);
        assertTrue(ranked.contains("Classic") && ranked.contains("Basic"), ranked);
    }

    @Test
    void checksNumericStockDirectlyAndInFollowUp() {
        when(products.getAllSanPham()).thenReturn(List.of(product(3, "Quần Jeans GABJ593")));
        for (String query : List.of("GABJ593 còn size 30 không?", "Mẫu này còn size 30 không?")) {
            String text = reply(query, query.startsWith("Mẫu") ? "Quần jean rẻ nhất" : null);
            assertTrue(text.contains("GABJ593") && text.contains("size 30") && text.contains("tồn 5"), text);
        }
        assertTrue(reply("GABJ593 còn size 31 không?", null).contains("chưa tìm thấy"));
    }

    @Test
    void respectsFormattedExclusiveLimit() {
        for (String amount : List.of("200.000đ", "200000đ", "200k")) {
            String text = reply("Áo polo dưới " + amount, null);
            assertTrue(text.contains("chưa tìm thấy"), text);
        }
    }

    @Test
    void appliesBothPriceBoundsWithoutTreatingDenAsBlack() {
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Trắng", "L", 350000), variant(1, "Đen", "M", 349999),
                variant(2, "Xanh", "L", 380000), variant(2, "Đen", "M", 520000)));
        String black = reply("Áo polo đen 350k", null);
        assertTrue(black.contains("349.999đ") && !black.contains("380.000đ"), black);
        String text = reply("Áo polo từ 350k đến 380k", null);
        assertTrue(text.contains("350.000đ") && text.contains("380.000đ")
                && !text.contains("349.999đ") && !text.contains("520.000đ"), text);
        assertTrue(reply("Áo polo đen từ 350.000đ đến 380.000đ", null).contains("chưa tìm thấy"));
        assertTrue(reply("Áo polo từ 400k đến 500k", null).contains("chưa tìm thấy"));
    }

    @Test
    void checksVoucherMinimumAgainstOrderAmountOnly() {
        when(vouchers.findAll()).thenReturn(List.of(GiamGia.builder().maCode("TORANO50K")
                .giaTriGiam(BigDecimal.valueOf(50000)).donHangToiThieu(BigDecimal.valueOf(400000)).build()));
        String text = reply("Mã TORANO50K dùng cho đơn 200k được không?", null);
        assertTrue(text.contains("chưa đủ") && text.contains("200.000đ") && text.contains("400.000đ"), text);
        String exact = reply("Mã TORANO50K dùng cho đơn 400.000đ được không?", null);
        assertTrue(exact.contains("đạt mức tối thiểu"), exact);
    }

    @Test
    void asksForMeasurementsBeforeShowingStock() {
        String text = reply("Tư vấn size giúp mình", null);
        assertTrue(text.contains("chiều cao") && text.contains("cân nặng") && text.contains("áo hoặc quần"), text);
    }

    @Test
    void selectsByDisplayedPositionAndChecksOnlyThatProductsStock() {
        when(products.getAllSanPham()).thenReturn(List.of(
                product(1, "Áo polo HSTP904"), product(2, "Áo polo HSTP391")));
        when(variants.getAllChiTietSanPham()).thenReturn(List.of(
                variant(1, "Đen", "M", 359200), variant(2, "Trắng", "M", 359200),
                variant(1, "Đen", "L", 359200)));
        var request = new ChatbotRequest();
        var history = new java.util.ArrayList<ChatbotRequest.ChatTurn>();
        request.setHistory(history);
        String first = "Shop ơi, có áo polo dưới 400k không?";
        String list = reply(first, null);
        history.add(turn("user", first));
        history.add(turn("assistant", list));
        request.setMessage("Mẫu thứ 3");
        assertTrue(service.reply(request, null).message().contains("chọn lại"));
        request.setMessage("Cho mình xem mẫu thứ 2");
        String selected = service.reply(request, null).message();
        assertTrue(selected.contains("HSTP391") && selected.contains("/san-pham/2")
                && !selected.contains("HSTP904"), selected);
        history.add(turn("user", request.getMessage()));
        history.add(turn("assistant", selected));
        request.setMessage("Mẫu này còn size M không?");
        String stock = service.reply(request, null).message();
        assertTrue(stock.contains("size M") && stock.contains("/san-pham/2") && !stock.contains("/san-pham/1"), stock);
        request.setMessage("Mẫu này còn size L không?");
        assertTrue(service.reply(request, null).message().contains("chưa tìm thấy"));
        request.setMessage("Chi tiết HSTP904");
        assertTrue(service.reply(request, null).message().contains("/san-pham/1"));
    }

    @Test
    void usesDisplayedLinksInsteadOfAssumingProductIdsMatchOrdinals() {
        var request = new ChatbotRequest();
        request.setHistory(List.of(turn("assistant", "• Basic\n  /san-pham/2\n• Classic\n  /san-pham/1")));
        request.setMessage("Cho mình xem mẫu thứ hai");
        String result = service.reply(request, null).message();
        assertTrue(result.contains("Classic") && !result.contains("Basic"), result);
    }

    private ChatbotRequest.ChatTurn turn(String role, String content) {
        var turn = new ChatbotRequest.ChatTurn();
        turn.setRole(role);
        turn.setContent(content);
        return turn;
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
