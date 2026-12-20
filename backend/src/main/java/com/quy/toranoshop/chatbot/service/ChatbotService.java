package com.quy.toranoshop.chatbot.service;

import com.quy.toranoshop.auth.service.AuthSessionService;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest;
import com.quy.toranoshop.chatbot.dto.ChatbotRequest.ChatTurn;
import com.quy.toranoshop.chatbot.dto.ChatbotResponse;
import com.quy.toranoshop.chatbot.model.ChatRole;
import com.quy.toranoshop.chitietkhuyenmai.entity.ChiTietKhuyenMai;
import com.quy.toranoshop.chitietkhuyenmai.repository.ChiTietKhuyenMaiRepository;
import com.quy.toranoshop.chitietsanpham.dto.ChiTietSanPhamResponse;
import com.quy.toranoshop.chitietsanpham.service.ChiTietSanPhamService;
import com.quy.toranoshop.donhang.dto.DonHangResponse;
import com.quy.toranoshop.donhang.service.DonHangService;
import com.quy.toranoshop.enums.LoaiHinhGiamGia;
import com.quy.toranoshop.enums.TinhTrang;
import com.quy.toranoshop.giamgia.entity.GiamGia;
import com.quy.toranoshop.giamgia.repository.GiamGiaRepository;
import com.quy.toranoshop.khuyenmai.entity.KhuyenMai;
import com.quy.toranoshop.khuyenmai.repository.KhuyenMaiRepository;
import com.quy.toranoshop.phuongthucthanhtoan.repository.PhuongThucThanhToanRepository;
import com.quy.toranoshop.phuongthucvanchuyen.repository.PhuongThucVanChuyenRepository;
import com.quy.toranoshop.sanpham.dto.SanPhamResponse;
import com.quy.toranoshop.sanpham.service.SanPhamService;
import com.quy.toranoshop.taikhoan.entity.TaiKhoan;
import java.io.IOException;
import java.math.BigDecimal;
import java.text.Normalizer;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class ChatbotService {

    private static final String CONTACT_REPLY = "Dạ thông tin này mình chưa có dữ liệu chi tiết để trả lời chính xác cho bạn. Bạn nhắn giúp mình qua bộ phận Chăm sóc khách hàng Torano để nhân viên hỗ trợ chu đáo ngay nha!";
    private static final String CONTACT_URL = "mailto:cskh@torano.vn";
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Set<String> STOP_WORDS = new java.util.HashSet<>(java.util.Arrays.asList(
            "cho", "toi", "minh", "ban", "shop", "torano", "co", "khong", "la", "bao", "nhieu",
            "nao", "gi", "giup", "tu", "van", "xin", "hoi", "ve", "voi", "mot", "nhe", "nha",
            "a", "cac", "nhung", "dang", "con", "hay", "the", "thoi", "can", "tim", "muon",
            "mua", "mac", "di", "phoi", "do", "size", "kich", "thuoc", "mau", "gia", "san",
            "pham", "ao", "quan", "khuyen", "mai", "chuong", "trinh", "uu", "dai", "giam",
            "sale", "voucher", "re", "nhat", "thap", "mem", "cai", "em", "anh", "ad", "admin",
            "oi", "goi", "xem", "thu", "loai", "kieu", "form", "chat", "lieu", "hang", "tien",
            "trang", "phuc", "chon", "kiem", "sam", "bo", "set", "outfit", "mix", "ket", "hop", "nam", "dep",
            "chi", "tiet", "cu", "nay", "kia", "hon", "ro", "dac", "diem", "thong", "tin", "ton", "kho", "luong",
            "dat", "cao", "cap", "duoi", "tren", "khoang", "tam", "vua", "gu", "style", "phong", "cach",
            "sang", "tram", "lich", "su", "lam", "tre", "trung", "nang", "dong", "thoai", "gon", "gang",
            "it", "binh", "dan", "tui", "mon",
            "dieu", "kien", "dung", "duoc", "den", "ngay", "phan", "code", "coupon", "hien", "tai", "du",
            "don", "biet", "ap", "trong"
    ));
    private static final Pattern WORDS = Pattern.compile("[^a-z0-9 ]");
    private static final Pattern WEIGHT_PATTERN = Pattern.compile("\\b(\\d{2,3})\\s*(?:kg|ki|ky|can)\\b");
    private static final Pattern HEIGHT_CM_PATTERN = Pattern.compile("(?:\\bcao\\s*(1[4-9]\\d|2[01]\\d)\\b|\\b(1[4-9]\\d|2[01]\\d)\\s*cm\\b)");
    private static final Pattern HEIGHT_M_PATTERN = Pattern.compile("\\b(?:1\\s*(?:m|met)|m)\\s*([4-9]\\d|[5-9])\\b");
    // Bound both ends so codes like TORANO50K and phrases like "30 không" are not amounts.
    private static final Pattern PRICE = Pattern.compile(
            "\\b(?:(\\d{1,4})\\s*(?:k|nghin|ngan)|(\\d{1,2})\\s*(?:trieu|tr)(?:\\s*(\\d{1,2}))?"
                    + "|(\\d{3,9})\\s*(?:d|dong|vnd))\\b");
    private static final Pattern PRICE_RANGE = Pattern.compile(PRICE.pattern() + " den " + PRICE.pattern());
    private static final Pattern THOUSANDS_SEPARATOR = Pattern.compile("(?<=\\d)[.,](?=\\d{3}(?!\\d))");
    private static final Pattern ORDER_AMOUNT = Pattern.compile("\\bdon(?: hang)?(?: tri gia| gia tri| tong)?\\s+");
    private static final Pattern PRODUCT_CODE_PATTERN = Pattern.compile("\\b(hstp\\d+|hstb\\d+|hatb\\d+|hsts\\d+|habf\\d+|habt\\d+|habi\\d+|gwcw\\d+|gwbw\\d+|gabj\\d+|hssb\\d+|gsbw\\d+|fsbk\\d+|gwcp\\d+|gwcf\\d+|gwcu\\d+|gaal\\d+|hsbk\\d+)\\b");
    private static final Pattern ORDER_CODE_PATTERN = Pattern.compile("\\b(?:ow[01]\\s*|dh\\s*)0*(\\d+)\\b");
    private static final Pattern PREVIOUS_ORDER = Pattern.compile("Đơn #((?:OW[01]-?|DH)?[0-9]+)\\b");

    private final ChatIntentClassifier classifier;
    private final AuthSessionService authSessionService;
    private final SanPhamService sanPhamService;
    private final ChiTietSanPhamService chiTietSanPhamService;
    private final ChiTietKhuyenMaiRepository chiTietKhuyenMaiRepository;
    private final KhuyenMaiRepository khuyenMaiRepository;
    private final DonHangService donHangService;
    private final PhuongThucThanhToanRepository phuongThucThanhToanRepository;
    private final PhuongThucVanChuyenRepository phuongThucVanChuyenRepository;
    private final GiamGiaRepository giamGiaRepository;
    private final GeminiAdviceClient gemini;

    public ChatbotService(ChatIntentClassifier classifier,
                          AuthSessionService authSessionService,
                          SanPhamService sanPhamService,
                          ChiTietSanPhamService chiTietSanPhamService,
                          ChiTietKhuyenMaiRepository chiTietKhuyenMaiRepository,
                          KhuyenMaiRepository khuyenMaiRepository,
                          DonHangService donHangService,
                          PhuongThucThanhToanRepository phuongThucThanhToanRepository,
                          PhuongThucVanChuyenRepository phuongThucVanChuyenRepository) {
        this(classifier, authSessionService, sanPhamService, chiTietSanPhamService,
                chiTietKhuyenMaiRepository, khuyenMaiRepository, donHangService,
                phuongThucThanhToanRepository, phuongThucVanChuyenRepository, null);
    }

    public ChatbotService(ChatIntentClassifier classifier,
                          AuthSessionService authSessionService,
                          SanPhamService sanPhamService,
                          ChiTietSanPhamService chiTietSanPhamService,
                          ChiTietKhuyenMaiRepository chiTietKhuyenMaiRepository,
                          KhuyenMaiRepository khuyenMaiRepository,
                          DonHangService donHangService,
                          PhuongThucThanhToanRepository phuongThucThanhToanRepository,
                          PhuongThucVanChuyenRepository phuongThucVanChuyenRepository,
                          GiamGiaRepository giamGiaRepository) {
        this(classifier, authSessionService, sanPhamService, chiTietSanPhamService,
                chiTietKhuyenMaiRepository, khuyenMaiRepository, donHangService,
                phuongThucThanhToanRepository, phuongThucVanChuyenRepository, giamGiaRepository,
                new GeminiAdviceClient("", "", 1));
    }

    @Autowired
    public ChatbotService(ChatIntentClassifier classifier,
                          AuthSessionService authSessionService,
                          SanPhamService sanPhamService,
                          ChiTietSanPhamService chiTietSanPhamService,
                          ChiTietKhuyenMaiRepository chiTietKhuyenMaiRepository,
                          KhuyenMaiRepository khuyenMaiRepository,
                          DonHangService donHangService,
                          PhuongThucThanhToanRepository phuongThucThanhToanRepository,
                          PhuongThucVanChuyenRepository phuongThucVanChuyenRepository,
                          GiamGiaRepository giamGiaRepository,
                          GeminiAdviceClient gemini) {
        this.classifier = classifier;
        this.authSessionService = authSessionService;
        this.sanPhamService = sanPhamService;
        this.chiTietSanPhamService = chiTietSanPhamService;
        this.chiTietKhuyenMaiRepository = chiTietKhuyenMaiRepository;
        this.khuyenMaiRepository = khuyenMaiRepository;
        this.donHangService = donHangService;
        this.phuongThucThanhToanRepository = phuongThucThanhToanRepository;
        this.phuongThucVanChuyenRepository = phuongThucVanChuyenRepository;
        this.giamGiaRepository = giamGiaRepository;
        this.gemini = gemini;
    }

    public ChatbotResponse reply(ChatbotRequest request, String token) {
        String message = ChatbotMessageValidator.validate(request == null ? null : request.getMessage());
        List<ChatTurn> history = recentHistory(request.getHistory());
        ChatRole role = classifier.classify(message, history);
        String normalized = normalize(message);
        boolean unknown = role == ChatRole.OUT_OF_SCOPE;
        if (unknown && (normalized.chars().distinct().count() < 2 || classifier.isExplicitlyOutOfScope(normalized) || isGreeting(normalized)
                || isThanks(normalized) || isGoodbye(normalized) || isAffirmation(normalized))) {
            return replyOutOfScope(message, role);
        }
        try {
            // Separate independent requests before selecting a single business domain.
            String[] parts = message.split("(?iu)\\s*(?:[;?,]|\\s+(?:và|đồng thời|ngoài ra|kèm theo)\\s+)\\s*", 2);
            if (parts.length == 2 && !parts[0].isBlank() && !parts[1].isBlank()) {
                ChatRole first = classifier.classify(parts[0]);
                ChatRole second = classifier.classify(parts[1]);
                boolean relatedCatalogueRequests = (first == ChatRole.PRODUCT || first == ChatRole.STYLING)
                        && (second == ChatRole.PRODUCT || second == ChatRole.STYLING);
                if (first != second && first != ChatRole.OUT_OF_SCOPE && second != ChatRole.OUT_OF_SCOPE
                        && !relatedCatalogueRequests) {
                    return combine(resolve(first, parts[0], history, token, message),
                            resolve(second, parts[1], history, token, message));
                }
            }
            if ((unknown || (role == ChatRole.PRODUCT && !hasSpecificProductCriteria(normalized)
                    && !asksForCheapest(message) && !asksForMostExpensive(message)
                    && !asksForSizeAdvice(message) && !asksForFitGuarantee(message) && history.isEmpty())) && gemini.configured()) {
                var lookups = gemini.plan(message, history);
                ChatbotResponse result = null;
                for (var lookup : lookups) {
                    var response = resolve(lookup.role(), lookup.query(), history, null, message, false);
                    result = result == null ? response : combine(result, response);
                }
                if (result != null) return result;
            }
            if (unknown) return replyOutOfScope(message, role);
            return resolve(role, message, history, token, message);
        } catch (IOException ex) {
            log.warn("Gemini unavailable task={} reason={}", role, ex.getClass().getSimpleName());
            return busy(role);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return busy(role);
        }
    }

    private ChatbotResponse combine(ChatbotResponse a, ChatbotResponse b) {
        return new ChatbotResponse(a.message() + "\n\n" + b.message(), a.role(),
                a.loginRequired() || b.loginRequired(), a.contactUrl() != null ? a.contactUrl() : b.contactUrl());
    }

    private ChatbotResponse busy(ChatRole role) {
        return new ChatbotResponse("Chatbot đang bận, vui lòng thử lại sau", role, false, CONTACT_URL);
    }

    private ChatbotResponse resolve(ChatRole role, String message, List<ChatTurn> history, String token, String original)
            throws IOException, InterruptedException {
        return resolve(role, message, history, token, original, true);
    }

    private ChatbotResponse resolve(ChatRole role, String message, List<ChatTurn> history, String token, String original,
                                    boolean allowLookupRecovery) throws IOException, InterruptedException {
        Optional<TaiKhoan> account = role == ChatRole.ORDER && asksForPersonalOrder(message)
                ? authSessionService.findAccount(token) : Optional.empty();
        if (asksForFitGuarantee(message)) {
            return new ChatbotResponse(
                    "Dạ mình chưa thể cam kết chắc chắn 100% mẫu này sẽ vừa hoàn toàn vì còn tùy thuộc vào phom dáng cơ thể và sở thích mặc ôm hay thoải mái của bạn.\n\nTuy nhiên bạn cứ nhắn chiều cao, cân nặng để mình đối chiếu bảng size chuẩn nhất nha. Ngoài ra Torano có hỗ trợ đổi size trong vòng 7 ngày kể từ khi nhận hàng nên bạn hoàn toàn yên tâm nhé! 😊",
                    role, false);
        }
        ProductSelection selection = role == ChatRole.PRODUCT
                ? productSelection(message, history) : ProductSelection.DEFAULT;
        if (role == ChatRole.PRODUCT && !selection.compare()) {
            String current = normalize(message);
            int position = ProductSelection.position(current);
            List<String> ids = ProductSelection.displayedIds(lastAssistantMessage(history));
            if (position >= 0) {
                if (position == 0 || position > ids.size()) {
                    return new ChatbotResponse("Mình chưa thấy mẫu ở vị trí đó. Bạn gửi mã sản phẩm hoặc chọn lại theo danh sách vừa xem nhé!", role, false);
                }
                selection = selection.select(ids.get(position - 1));
            } else if (ids.size() == 1 && !hasSpecificProductType(current) && requestedGarment(current) == null
                    && (asksForProductDetails(message) || asksForProductLink(message)
                        || detectRequestedSize(message) != null || containsAnyKeyword(current, "mau nay", "cai nay"))) {
                selection = selection.select(ids.get(0));
            }
        }
        Optional<ChatbotResponse> clarification = clarifyIfAmbiguous(role, message, original, history, selection);
        if (clarification.isPresent()) {
            return clarification.get();
        }
        if (role == ChatRole.ORDER && asksForPersonalOrder(message) && account.isEmpty()) {
            return new ChatbotResponse(
                    "Dạ để bảo mật thông tin, bạn vui lòng đăng nhập tài khoản Torano giúp mình nha. Sau khi đăng nhập xong, bạn nhắn lại là mình kiểm tra trạng thái đơn hàng cho bạn ngay ạ!",
                    role, true);
        }
        if (role == ChatRole.ORDER && containsAnyKeyword(normalize(message),
                "chinh sach thanh toan", "chinh sach van chuyen", "chinh sach giao hang")) {
            return new ChatbotResponse("Khi đặt hàng, bạn nhập địa chỉ giao hàng, chọn đơn vị vận chuyển và "
                    + "phương thức thanh toán. Với VietQR hoặc ví VNPAY, hệ thống hiển thị mã QR sau khi bạn đặt hàng. "
                    + "Bạn có thể liên hệ Torano để hỏi thêm về điều kiện áp dụng.", role, false, CONTACT_URL);
        }
        if (role == ChatRole.ORDER && mentionsUnsupportedPolicy(message)) {
            return new ChatbotResponse(CONTACT_REPLY, role, false, CONTACT_URL);
        }
        if (role == ChatRole.ORDER && asksForExchangePolicy(message)) {
            return new ChatbotResponse(renderExchangePolicy(), role, false);
        }

        Object facts = loadFacts(role, message, history, account, selection);
        if (facts == null && allowLookupRecovery && gemini.configured()
                && (role == ChatRole.PRODUCT || role == ChatRole.STYLING)) {
            for (var lookup : gemini.plan(message, history)) {
                if (lookup.role() == ChatRole.PRODUCT || lookup.role() == ChatRole.STYLING) {
                    return resolve(lookup.role(), lookup.query(), history, token, original, false);
                }
            }
        }
        if (facts == null) {
            String fallback = switch (role) {
                case PROMOTION -> "Dạ hiện tại mình chưa thấy chương trình khuyến mãi hay mã giảm giá nào khớp với yêu cầu của bạn. Bạn có muốn mình gợi ý vài mẫu đang có giá tốt tại shop không nè?";
                case ORDER -> CONTACT_REPLY;
                case PRODUCT -> asksForSizeAdvice(message)
                        ? renderSizeAdviceFallback(message)
                        : "Dạ mình chưa tìm thấy mẫu hoặc màu, size nào đang còn hàng khớp với yêu cầu của bạn. Bạn thử chọn màu sắc, kích thước hoặc khoảng giá khác để mình kiểm tra lại giúp bạn nha!";
                case STYLING -> "Mình chưa tìm thấy bộ áo và quần còn hàng phù hợp. Bạn muốn thử màu khác hoặc điều chỉnh ngân sách không?";
                case OUT_OF_SCOPE -> "Dạ bạn chia sẻ thêm một chút về nhu cầu để mình hỗ trợ bạn chu đáo hơn nha 😊";
            };
            return new ChatbotResponse(fallback, role, false, CONTACT_URL);
        }
        if (facts instanceof List<?> rows && rows.isEmpty()) {
            boolean specificOrder = Pattern.compile("(?iu)\\b(?:OW[01]-?\\d+|DH\\s*\\d+)\\b")
                    .matcher(message).find()
                    || (containsAnyKeyword(normalize(message), "don do", "don nay")
                        && extractRequestedOrderNumber(lastAssistantMessage(history)) != null);
            return new ChatbotResponse(
                    "Dạ mình vừa kiểm tra nhưng chưa thấy có đơn hàng nào khớp dưới tài khoản của bạn. "
                            + "Bạn kiểm tra lại mã đơn hoặc liên hệ CSKH để được hỗ trợ nha! 😊",
                    role, false, specificOrder ? null : CONTACT_URL);
        }
        if (role == ChatRole.PROMOTION) {
            return new ChatbotResponse(renderPromotionFacts(facts, message, history), role, false);
        }
        if (role == ChatRole.ORDER) {
            return renderOrderFacts(facts, message, role);
        }
        if (!gemini.configured()) throw new IOException("Gemini not configured");
        boolean comparison = role == ChatRole.PRODUCT && selection.compare();
        boolean link = asksForProductLink(message);
        String cards;
        if (comparison) cards = renderComparison(facts, selection, asksForMostExpensive(message), true);
        else if (link) cards = renderProductLinks(facts, true);
        else if (role == ChatRole.PRODUCT) cards = renderProductFacts(facts, message, history, true);
        else cards = renderStylingFacts(facts, message, history, true);

        @SuppressWarnings("unchecked")
        var catalogue = (List<Map<String, Object>>) facts;
        String consultation = gemini.consult(role, original, history, catalogue, cards);
        return new ChatbotResponse(consultation, role, false);
    }

    private List<ChatTurn> recentHistory(List<ChatTurn> history) {
        if (history == null) return List.of();
        return history.subList(Math.max(0, history.size() - 8), history.size()).stream()
                .filter(turn -> turn != null && turn.getContent() != null && !turn.getContent().isBlank())
                .filter(turn -> "assistant".equals(turn.getRole()) || "user".equals(turn.getRole()))
                .filter(turn -> turn.getContent().length() <= ("user".equals(turn.getRole())
                        ? ChatbotMessageValidator.MAX_MESSAGE_LENGTH : 4000))
                .toList();
    }

    private ChatbotResponse replyOutOfScope(String message, ChatRole role) {
        String normalized = normalize(message);
        if (containsAnyKeyword(normalized, "gap nhan vien", "cskh", "hotline", "cham soc khach hang")) {
            return new ChatbotResponse("Bạn có thể liên hệ trực tiếp bộ phận CSKH Torano qua email bên dưới nhé.", role, false, CONTACT_URL);
        }
        if (isGreeting(normalized)) {
            return new ChatbotResponse(
                    "Dạ Torano xin chào bạn! 👋 Mình có thể giúp bạn tìm mẫu áo quần, gợi ý phối đồ, tư vấn chọn size hoặc kiểm tra khuyến mãi và đơn hàng.\n\nBạn đang cần mình hỗ trợ mục nào cứ nhắn mình nha! 😊",
                    role, false);
        }
        if (isThanks(normalized)) {
            return new ChatbotResponse(
                    "Dạ không có gì đâu ạ! 🥰 Cần xem thêm mẫu đồ, tư vấn size hay mã giảm giá nào khác thì bạn cứ nhắn mình nhé!",
                    role, false);
        }
        if (isGoodbye(normalized)) {
            return new ChatbotResponse(
                    "Dạ tạm biệt bạn nha! 👋 Cảm ơn bạn đã ghé thăm Torano, hẹn gặp lại bạn sớm nhé!",
                    role, false);
        }
        if (isAffirmation(normalized)) {
            return new ChatbotResponse(
                    "Dạ vâng ạ! 😊 Bạn muốn mình tìm tiếp mẫu trang phục nào, tư vấn chọn size hay xem các mã giảm giá hiện có tại shop nè?",
                    role, false);
        }
        return new ChatbotResponse(
                "Dạ mình là trợ lý tư vấn thời trang của Torano nên câu hỏi này hơi nằm ngoài phạm vi hỗ trợ của mình rồi 😅\n\nBạn cần tìm mẫu áo quần, tư vấn chọn size, phối đồ hay kiểm tra ưu đãi và đơn hàng thì cứ nhắn mình hỗ trợ ngay nha!",
                role, false, CONTACT_URL);
    }

    private boolean isGreeting(String normalized) {
        return Set.of("chao", "xin chao", "hello", "hi", "alo", "hey", "chao shop", "shop oi",
                "chao ban", "chao ad", "ad oi", "torano oi", "co ai o day khong", "hi shop", "hello shop").contains(normalized)
                || normalized.startsWith("xin chao ") || normalized.startsWith("chao shop ");
    }

    private boolean isThanks(String normalized) {
        return Set.of("cam on", "cam on nha", "cam on nhe", "cam on shop", "cam on ban",
                "thanks", "thank you", "tks", "thank", "ok cam on", "oke cam on", "da cam on").contains(normalized)
                || normalized.startsWith("cam on ");
    }

    private boolean isGoodbye(String normalized) {
        return Set.of("tam biet", "bye", "bai bai", "goodbye", "hen gap lai", "pp", "bye shop").contains(normalized);
    }

    private boolean isAffirmation(String normalized) {
        return Set.of("ok", "oke", "okay", "uk", "uhm", "vang", "da", "duoc", "tot", "hay qua", "tuyet").contains(normalized);
    }

    private Optional<ChatbotResponse> clarifyIfAmbiguous(ChatRole role, String message, String fullContext,
                                                        List<ChatTurn> history, ProductSelection selection) {
        String normalized = normalize(message);
        String combinedContext = normalize(fullContext + " " + recentUserContext(history, role));

        if (role == ChatRole.STYLING) {
            boolean hasOccasion = hasStylingOccasion(combinedContext);
            boolean hasPreference = hasStylingStyleOrItemOrColor(combinedContext);
            if (!hasOccasion && !hasPreference) {
                return Optional.of(new ChatbotResponse(
                        "Dạ mình sẵn sàng phối đồ cho bạn ngay nha! ✨\n\n" +
                        "Để chọn được bộ đồ hợp nhất, bạn cho mình biết thêm nhé:\n" +
                        "• Bạn dự định mặc đi đâu ạ?\n" +
                        "• Bạn thích phong cách lịch sự, trẻ trung năng động hay thoải mái tối giản?\n" +
                        "• Bạn có ưu tiên loại áo quần hay tông màu nào không?",
                        role, false));
            }
            if (hasOccasion && !hasPreference) {
                String occasionLabel = detectOccasionLabel(combinedContext);
                return Optional.of(new ChatbotResponse(
                        "Dạ để mình lên bộ đồ mặc " + occasionLabel + " chuẩn gu bạn nhất, bạn cho mình hỏi thêm nha:\n" +
                        "• Bạn thích phong cách trẻ trung năng động, thoải mái mát mẻ hay lịch sự, chỉn chu?\n" +
                        "• Bạn muốn phối kiểu áo, quần nào và thích tông màu sáng hay trầm ạ?",
                        role, false));
            }
            return Optional.empty();
        }

        if (role == ChatRole.PRODUCT) {
            if (needsComparisonCriteria(normalized)) {
                return Optional.of(new ChatbotResponse(
                        "Bạn muốn so sánh áo hay quần? Cho mình biết ngân sách hoặc mã mẫu bạn thích nhé. Mình có thể so sánh giá, màu và size còn hàng.",
                        role, false));
            }
            if (selection.productId() != null || selection.count() > 0 || asksForProductDetails(message) || asksForCheapest(message) || asksForMostExpensive(message) || asksForProductLink(message)) {
                return Optional.empty();
            }
            if (asksForSizeAdvice(message)) {
                if (!hasBodyMeasurements(combinedContext)) {
                    return Optional.of(new ChatbotResponse(
                            "Dạ để mình tư vấn size chuẩn nhất, bạn cho mình xin chiều cao, cân nặng và dòng áo hoặc quần bạn đang muốn chọn nhé! 📏",
                            role, false));
                }
                if (!hasSpecificProductType(combinedContext)) {
                    String sizeSuggestion = suggestSizeFromMeasurements(combinedContext);
                    String garmentAsk;
                    if ("TOP".equals(requestedGarment(combinedContext))) {
                        garmentAsk = "Bạn đang muốn chọn dòng áo nào như áo polo, sơ mi, áo thun hay áo khoác để mình lọc mẫu còn sẵn size cho bạn nha?";
                    } else if ("BOTTOM".equals(requestedGarment(combinedContext))) {
                        garmentAsk = "Bạn đang muốn chọn dòng quần nào như quần âu, kaki, jeans hay quần short để mình lọc mẫu còn sẵn size cho bạn nha?";
                    } else {
                        garmentAsk = "Bạn đang tìm dòng áo hay quần nào để mình lọc đúng mẫu còn sẵn size cho bạn nha?";
                    }
                    return Optional.of(new ChatbotResponse(
                            "Dạ " + (sizeSuggestion != null ? sizeSuggestion : "mình đã ghi nhận số đo của bạn rồi nha!") + "\n\n" +
                            garmentAsk,
                            role, false));
                }
                return Optional.empty();
            }
            if (!hasSpecificProductCriteria(combinedContext)) {
                if (normalized.equals("ao") || normalized.contains("tim ao") || normalized.contains("mua ao") || normalized.contains("tu van ao")) {
                    return Optional.of(new ChatbotResponse(
                            "Dạ hiện Torano có áo polo, áo sơ mi, áo thun và áo khoác phao. Bạn đang muốn tìm dòng áo nào và thích tông màu gì để mình gợi ý mẫu phù hợp nha?",
                            role, false));
                }
                if (normalized.equals("quan") || normalized.contains("tim quan") || normalized.contains("mua quan") || normalized.contains("tu van quan")) {
                    return Optional.of(new ChatbotResponse(
                            "Dạ hiện Torano có quần âu, quần kaki, quần jeans và quần short. Bạn đang muốn tìm dòng quần nào và thích màu gì để mình lọc mẫu chuẩn cho bạn nha?",
                            role, false));
                }
                return Optional.of(new ChatbotResponse(
                        "Dạ bạn đang muốn tìm loại trang phục nào, phong cách và tông màu ra sao để mình chọn mẫu phù hợp nhất cho bạn nha?",
                        role, false));
            }
            return Optional.empty();
        }

        if (role == ChatRole.ORDER) {
            if (isAmbiguousOrderRequest(normalized) && !asksForPersonalOrder(message) && !isGeneralTrackingQuestion(normalized) && !asksForExchangePolicy(message) && !mentionsUnsupportedPolicy(message)) {
                return Optional.of(new ChatbotResponse(
                        "Dạ bạn đang cần mình kiểm tra trạng thái đơn hàng đã đặt, xem phí vận chuyển, hình thức thanh toán hay chính sách đổi trả ạ?",
                        role, false));
            }
        }
        return Optional.empty();
    }

    private String recentUserContext(List<ChatTurn> history, ChatRole targetRole) {
        if (history == null || history.isEmpty()) return "";
        List<String> recent = new ArrayList<>();
        for (int i = history.size() - 1; i >= 0 && recent.size() < 2; i--) {
            ChatTurn turn = history.get(i);
            if (turn == null || !"user".equals(turn.getRole()) || turn.getContent() == null) continue;
            ChatRole turnRole = classifier.classify(turn.getContent());
            if (turnRole == targetRole || turnRole == ChatRole.PRODUCT || turnRole == ChatRole.STYLING || turnRole == ChatRole.OUT_OF_SCOPE) {
                recent.add(0, turn.getContent());
            }
        }
        return String.join(" ", recent);
    }

    private String lastAssistantMessage(List<ChatTurn> history) {
        if (history == null || history.isEmpty()) return "";
        for (int i = history.size() - 1; i >= 0; i--) {
            ChatTurn turn = history.get(i);
            if (turn != null && "assistant".equals(turn.getRole()) && turn.getContent() != null) {
                return turn.getContent();
            }
        }
        return "";
    }

    private boolean hasStylingOccasion(String text) {
        return containsAnyKeyword(text,
                "di lam", "cong so", "di choi", "dao pho", "hen ho", "cuoi tuan", "di tiec",
                "buoi tiec", "gap doi tac", "gap khach hang", "dam cuoi", "du lich", "di bien", "bien",
                "mua he", "mua dong", "thu dong");
    }

    private boolean hasStylingStyleOrItemOrColor(String text) {
        return containsAnyKeyword(text,
                "lich su", "lich lam", "chin chu", "banh bao", "sang trong",
                "tre trung", "nang dong", "thoai mai", "mat me", "gon gang", "toi gian", "ca tinh", "phong khoang",
                "polo", "so mi", "somi", "thun", "tshirt", "khoac", "phao", "quan au", "quan tay", "kaki", "khaki", "dui", "jean", "jeans", "short", "shorts",
                "ngan tay", "dai tay", "hoa tiet", "tron",
                "den", "trang", "xam", "xanh", "navy", "nau", "be", "kem", "reu", "hong", "mau sang", "mau toi", "mau tram");
    }

    private String detectOccasionLabel(String text) {
        if (text.contains("bien")) return "đi chơi biển";
        if (text.contains("du lich")) return "đi du lịch";
        if (text.contains("di lam") || text.contains("cong so")) return "đi làm công sở";
        if (text.contains("hen ho")) return "đi hẹn hò";
        if (text.contains("di tiec") || text.contains("buoi tiec") || text.contains("dam cuoi")) return "đi tiệc";
        if (text.contains("dao pho") || text.contains("cuoi tuan") || text.contains("di choi")) return "đi chơi, dạo phố";
        return "cho dịp này";
    }

    private boolean hasSpecificProductType(String text) {
        return containsAnyKeyword(text,
                "polo", "so mi", "somi", "thun", "tshirt", "t shirt", "phong", "khoac", "phao",
                "quan au", "quan tay", "quan vai", "kaki", "khaki", "dui", "quan gio",
                "jean", "jeans", "short", "shorts", "quan ngo", "that lung", "day nit", "phu kien",
                "hstp", "hstb", "hatb", "hsts", "habf", "habt", "habi", "gwcw", "gwbw", "gabj", "hssb", "gsbw", "fsbk", "gwcp", "gwcf", "gwcu", "gaal", "hsbk", "seamless");
    }

    private boolean hasSpecificProductCriteria(String text) {
        if (hasSpecificProductType(text) || parseBudget(text) != null || !detectColors(text).isEmpty()) {
            return true;
        }
        String withoutMeasurements = WEIGHT_PATTERN.matcher(text).replaceAll(" ");
        withoutMeasurements = HEIGHT_CM_PATTERN.matcher(withoutMeasurements).replaceAll(" ");
        withoutMeasurements = HEIGHT_M_PATTERN.matcher(withoutMeasurements).replaceAll(" ");
        return !terms(withoutMeasurements).isEmpty();
    }

    private boolean isAmbiguousOrderRequest(String normalized) {
        return Set.of("don hang", "ho tro don hang", "hoi ve don hang", "tu van don hang", "dat hang", "mua hang").contains(normalized);
    }

    private boolean containsAnyKeyword(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw)) return true;
        }
        return false;
    }

    private boolean needsComparisonCriteria(String text) {
        if (!ProductSelection.asksToCompare(text)) return false;
        boolean hasCategory = requestedGarment(text) != null || hasSpecificProductType(text);
        return (!hasCategory && !asksForCheapest(text) && !asksForMostExpensive(text)) || (text.contains("tot nhat") && parseBudget(text) == null
                && !asksForCheapest(text) && !asksForMostExpensive(text)
                && !PRODUCT_CODE_PATTERN.matcher(text).find());
    }

    private ProductSelection productSelection(String message, List<ChatTurn> history) {
        String current = normalize(message);
        // Only inherit an unanswered comparison from the immediately preceding user turn.
        for (int i = history.size() - 1; i >= 0; i--) {
            ChatTurn turn = history.get(i);
            if (!"user".equals(turn.getRole())) continue;
            String previous = normalize(turn.getContent());
            if (needsComparisonCriteria(previous) && classifier.classify(previous) == ChatRole.PRODUCT
                    && (requestedGarment(current) != null || hasSpecificProductType(current)
                        || parseBudget(current) != null || asksForCheapest(current) || asksForMostExpensive(current))
                    && !ProductSelection.asksToCompare(current) && !asksForProductLink(message)
                    && !asksForSizeAdvice(message)) {
                return ProductSelection.parse(current, previous);
            }
            break;
        }
        return ProductSelection.parse(current, "");
    }

    private Object loadFacts(ChatRole role, String message, List<ChatTurn> history, Optional<TaiKhoan> account,
                             ProductSelection selection) {
        return switch (role) {
            case PRODUCT, STYLING -> productFacts(message, history, role == ChatRole.STYLING, selection);
            case PROMOTION -> promotionFacts(message, history);
            case ORDER -> orderFacts(message, history, account);
            case OUT_OF_SCOPE -> null;
        };
    }

    private Object productFacts(String message, List<ChatTurn> history, boolean styling, ProductSelection selection) {
        List<SanPhamResponse> products = sanPhamService.getAllSanPham().stream()
                .filter(product -> product.getTinhTrang() == TinhTrang.DANG_BAN)
                .toList();
        Map<Long, List<ChiTietSanPhamResponse>> variants = chiTietSanPhamService.getAllChiTietSanPham().stream()
                .filter(variant -> variant.getTinhTrang() == TinhTrang.DANG_BAN)
                .filter(variant -> variant.getMaSanPham() != null && variant.getDonGia() != null)
                .filter(variant -> variant.getSoLuongTon() != null && variant.getSoLuongTon() > 0)
                .collect(Collectors.groupingBy(ChiTietSanPhamResponse::getMaSanPham));

        String normalizedMsg = normalize(message);
        boolean cheapest = asksForCheapest(message);
        boolean mostExpensive = asksForMostExpensive(message);
        boolean hasOwnSubtype = hasSpecificProductType(normalizedMsg);
        String requestedGarment = requestedGarment(message);
        boolean globalPriceSuperlative = (cheapest || mostExpensive)
                && !hasOwnSubtype
                && requestedGarment == null
                && (normalizedMsg.contains("san pham") || normalizedMsg.contains("shop") || normalizedMsg.contains("cua hang") || normalizedMsg.contains("do nao") || normalizedMsg.contains("mon nao"));
        String priorContext = (!hasOwnSubtype && requestedGarment == null && !globalPriceSuperlative) ? lastProductQuestion(history) : "";
        if (selection.productId() == null && asksForProductDetails(message) && !hasOwnSubtype) {
            priorContext = priorContext + " " + extractProductCodes(lastAssistantMessage(history));
        }
        String searchContext = (message + " " + priorContext).trim();
        String effectiveGarment = requestedGarment != null ? requestedGarment : (globalPriceSuperlative ? null : requestedGarment(searchContext));

        List<String> targetSubtypes = detectSubtypes((hasOwnSubtype || globalPriceSuperlative) ? normalizedMsg : normalize(searchContext));
        List<String> targetColors = detectColors(normalizedMsg.isEmpty() ? normalize(searchContext) : normalizedMsg);
        if (targetColors.isEmpty() && !globalPriceSuperlative) targetColors = detectColors(normalize(searchContext));
        String targetSize = detectRequestedSize(searchContext);
        BudgetFilter budget = Optional.ofNullable(parseBudget(message)).orElse(parseBudget(priorContext));
        String normalizedContext = normalize(searchContext);
        List<String> topColors = styling ? garmentColors(normalizedContext, true, targetColors) : targetColors;
        List<String> bottomColors = styling ? garmentColors(normalizedContext, false, targetColors) : targetColors;
        Set<String> terms = selection.productId() != null ? Set.of() : terms((hasOwnSubtype || globalPriceSuperlative) ? message : searchContext);

        // Colors are variant attributes, not required keywords in the product description.
        if (!terms.isEmpty() && !targetColors.isEmpty()) {
            for (String color : detectColors(normalizedContext)) {
                terms.removeAll(List.of(color.split(" ")));
            }
            terms.removeAll(Set.of("grey", "sang", "tong"));
        }

        String topSize = styling ? stylingSize(normalizedContext, true) : targetSize;
        String bottomSize = styling ? stylingSize(normalizedContext, false) : targetSize;
        List<Map<String, Object>> facts = new ArrayList<>();
        for (SanPhamResponse product : products) {
            if (selection.productId() != null && !selection.productId().equals(String.valueOf(product.getMaSanPham()))) continue;
            List<ChiTietSanPhamResponse> productVariants = variants.getOrDefault(product.getMaSanPham(), List.of());
            if (productVariants.isEmpty()) continue;

            String productText = normalize(product.getTenSanPham() + " " + product.getTenDanhMuc());
            String searchable = normalize(product.getTenSanPham() + " " + product.getTenDanhMuc() + " " + product.getThuongHieu() + " " + product.getMoTa());

            if (!styling) {
                boolean matchesCategory = effectiveGarment == null ||
                        ("TOP".equals(effectiveGarment) ? isTopProduct(product.getTenSanPham(), product.getTenDanhMuc()) :
                                "BOTTOM".equals(effectiveGarment) ? isBottomProduct(product.getTenSanPham(), product.getTenDanhMuc()) :
                                        isAccessoryProduct(product.getTenSanPham(), product.getTenDanhMuc()));
                if (!matchesCategory) continue;

                if (!targetSubtypes.isEmpty() && targetSubtypes.stream().noneMatch(st -> matchesSubtype(productText, st))) {
                    continue;
                }
                if (targetSubtypes.isEmpty() && !terms.isEmpty() && terms.stream().noneMatch(searchable::contains)) {
                    continue;
                }
            }

            boolean top = isTopProduct(product.getTenSanPham(), product.getTenDanhMuc());
            List<String> finalColors = top ? topColors : bottomColors;
            String size = top ? topSize : bottomSize;
            List<ChiTietSanPhamResponse> filteredVariants = productVariants.stream()
                    .filter(v -> finalColors.isEmpty() || matchesAnyColor(v.getTenMau(), finalColors))
                    .filter(v -> size == null || size.equalsIgnoreCase(v.getTenKichThuoc()))
                    .filter(v -> styling || budget == null || budget.matches(v.getDonGia()))
                    .toList();

            if (filteredVariants.isEmpty()) continue;
            if (!styling && (cheapest || mostExpensive)) {
                Comparator<ChiTietSanPhamResponse> byPrice = Comparator.comparing(ChiTietSanPhamResponse::getDonGia);
                filteredVariants = List.of(filteredVariants.stream().min(mostExpensive ? byPrice.reversed() : byPrice).orElseThrow());
            }

            List<Map<String, Object>> variantFacts = filteredVariants.stream()
                    .map(styling ? this::stylingVariantFact : this::variantFact)
                    .toList();
            if (variantFacts.isEmpty()) continue;

            Map<String, Object> fact = new LinkedHashMap<>();
            fact.put("maSanPham", product.getMaSanPham());
            fact.put("ten", product.getTenSanPham());
            fact.put("danhMuc", product.getTenDanhMuc());
            fact.put("thuongHieu", product.getThuongHieu());
            fact.put("moTa", truncate(product.getMoTa(), styling ? 500 : 350));
            fact.put("bienTheDangBan", variantFacts);
            facts.add(fact);
        }

        if (styling) {
            facts = selectStylingProducts(facts, searchContext, targetColors, budget);
        } else if (cheapest || mostExpensive || selection.compare()) {
            Comparator<Map<String, Object>> byPrice = Comparator.comparing(this::cheapestPrice);
            facts.sort(mostExpensive ? byPrice.reversed() : byPrice);
        }
        if (!styling) {
            int limit = selection.count() > 0 ? selection.count() : 5;
            if ((cheapest || mostExpensive) && selection.count() == 0 && !facts.isEmpty()) {
                BigDecimal best = cheapestPrice(facts.get(0));
                facts.removeIf(product -> cheapestPrice(product).compareTo(best) != 0);
            }
            if (facts.size() > limit) facts = facts.subList(0, limit);
        }
        return facts.isEmpty() ? null : facts;
    }

    private String extractProductCodes(String text) {
        if (text == null || text.isBlank()) return "";
        String normalized = normalize(text);
        Matcher m = PRODUCT_CODE_PATTERN.matcher(normalized);
        List<String> codes = new ArrayList<>();
        while (m.find()) {
            codes.add(m.group(1));
        }
        return String.join(" ", codes);
    }

    private List<String> detectSubtypes(String normalized) {
        List<String> types = new ArrayList<>();
        Matcher codeMatcher = PRODUCT_CODE_PATTERN.matcher(normalized);
        while (codeMatcher.find()) {
            types.add("CODE:" + codeMatcher.group(1));
        }
        if (!types.isEmpty()) return types;

        if (normalized.contains("polo")) types.add("POLO");
        if (normalized.contains("so mi") || normalized.contains("somi")) types.add("SO_MI");
        if (normalized.contains("thun") || normalized.contains("tshirt") || normalized.contains("t shirt") || normalized.contains("ao phong")) types.add("THUN");
        if (normalized.contains("khoac") || normalized.contains("phao")) types.add("KHOAC");
        if (normalized.contains("quan au") || normalized.contains("quan tay") || normalized.contains("quan vai") || normalized.contains("sidetab")) types.add("QUAN_AU");
        if (normalized.contains("jean") || normalized.contains("jeans") || normalized.contains("quan bo")) types.add("JEANS");
        if (normalized.contains("short") || normalized.contains("shorts") || normalized.contains("quan ngo")) types.add("SHORT");
        if (normalized.contains("kaki") || normalized.contains("khaki") || normalized.contains("quan dui") || normalized.contains("quan gio")) types.add("KAKI");
        if (normalized.contains("that lung") || normalized.contains("day nit") || normalized.contains("phu kien")) types.add("PHU_KIEN");
        return types;
    }

    private boolean matchesSubtype(String productText, String subtype) {
        if (subtype.startsWith("CODE:")) {
            return (" " + productText + " ").contains(" " + subtype.substring(5) + " ");
        }
        return switch (subtype) {
            case "POLO" -> productText.contains("polo");
            case "SO_MI" -> productText.contains("so mi");
            case "THUN" -> productText.contains("thun") || productText.contains("tshirt");
            case "KHOAC" -> productText.contains("khoac") || productText.contains("phao");
            case "QUAN_AU" -> productText.contains("quan au");
            case "JEANS" -> productText.contains("jean");
            case "SHORT" -> productText.contains("short");
            case "KAKI" -> (productText.contains("kaki") || productText.contains("khaki") || productText.contains("quan dui") || productText.contains("quan gio")) && !productText.contains("short");
            case "PHU_KIEN" -> productText.contains("that lung") || productText.contains("phu kien");
            default -> true;
        };
    }

    private List<String> detectColors(String normalized) {
        // "đến" and "đen" both normalize to "den". Remove only complete price ranges.
        normalized = PRICE_RANGE.matcher(normalized).replaceAll(" ");
        List<String> colors = new ArrayList<>();
        if (Pattern.compile("\\bden\\b").matcher(normalized).find()) colors.add("den");
        if (Pattern.compile("\\btrang\\b").matcher(normalized).find() && !normalized.contains("trang phuc") && !normalized.contains("trang thai") && !normalized.contains("trang san pham")) colors.add("trang");
        if (Pattern.compile("\\bkem\\b").matcher(normalized).find()) colors.add("kem");
        if (Pattern.compile("\\b(xam|grey)\\b").matcher(normalized).find()) colors.add("xam");
        if (Pattern.compile("\\bnavy\\b").matcher(normalized).find()) colors.add("navy");
        else if (Pattern.compile("\\bxanh\\b").matcher(normalized).find()) colors.add("xanh");
        Matcher brown = Pattern.compile("\\bnau(?: nhat| dam)?\\b").matcher(normalized);
        while (brown.find()) colors.add(brown.group());
        if (Pattern.compile("\\bbe\\b").matcher(normalized).find() && !normalized.contains("ban be")) colors.add("be");
        if (Pattern.compile("\\breu\\b").matcher(normalized).find()) colors.add("reu");
        if (Pattern.compile("\\bhong\\b").matcher(normalized).find()) colors.add("hong");
        if (colors.isEmpty()) {
            if (containsAnyKeyword(normalized, "trung tinh", "neutral", "earth tone", "tone dat")) {
                colors.addAll(List.of("den", "trang", "kem", "be", "xam", "navy", "nau"));
            } else if (normalized.contains("mau sang") || normalized.contains("tong sang")) {
                colors.addAll(List.of("trang", "kem", "be", "xam nhat", "xanh da troi"));
            } else if (normalized.contains("mau toi") || normalized.contains("mau tram") || normalized.contains("tong tram") || normalized.contains("tong toi")) {
                colors.addAll(List.of("den", "navy", "xam dam", "nau"));
            }
        }
        return colors;
    }

    private boolean matchesAnyColor(String variantColor, List<String> targetColors) {
        if (variantColor == null) return false;
        String normColor = normalize(variantColor);
        return targetColors.stream().anyMatch(c -> normColor.contains(c) || (c.equals("xanh") && (normColor.contains("navy") || normColor.contains("blue"))));
    }

    private static final Pattern REQUESTED_SIZE = Pattern.compile("\\bsize\\s*(xxxl|xxl|xl|l|m|s|xs|[2-4]\\d)\\b");
    private static final Pattern GARMENT = Pattern.compile("\\b(ao|polo|so mi|thun|khoac|quan|jean|jeans|kaki|khaki|short|shorts)\\b");

    private String detectRequestedSize(String message) {
        Matcher match = REQUESTED_SIZE.matcher(normalize(message));
        return match.find() ? match.group(1).toUpperCase(Locale.ROOT) : null;
    }

    private String stylingSize(String normalized, boolean top) {
        Matcher sizes = REQUESTED_SIZE.matcher(normalized);
        while (sizes.find()) {
            String size = sizes.group(1);
            if (top != Character.isDigit(size.charAt(0))) return size.toUpperCase(Locale.ROOT);
        }
        return null;
    }

    // A color following a garment applies to that item only, e.g. "áo trắng với quần đen".
    private List<String> garmentColors(String normalized, boolean top, List<String> fallback) {
        String input = normalized.replace("quan ao", " ");
        Matcher garments = GARMENT.matcher(input);
        int start = 0;
        boolean currentTop = false;
        boolean scoped = false;
        List<String> colors = new ArrayList<>();
        while (true) {
            boolean found = garments.find();
            if (start > 0) {
                List<String> itemColors = detectColors(input.substring(start, found ? garments.start() : input.length()));
                if (!itemColors.isEmpty()) scoped = true;
                if (currentTop == top) colors.addAll(itemColors);
            }
            if (!found) break;
            currentTop = "TOP".equals(requestedGarment(garments.group()));
            start = garments.end();
        }
        return scoped ? colors : fallback;
    }

    private record BudgetFilter(BigDecimal min, BigDecimal max) {
        boolean matches(BigDecimal price) {
            if (price == null) return false;
            if (min != null && price.compareTo(min) < 0) return false;
            if (max != null && price.compareTo(max) > 0) return false;
            return true;
        }
    }

    private BigDecimal priceValue(Matcher price) {
        if (price.group(1) != null) return new BigDecimal(price.group(1)).movePointRight(3);
        if (price.group(4) != null) return new BigDecimal(price.group(4));
        String fraction = price.group(3);
        return new BigDecimal(price.group(2) + (fraction == null ? "" : "." + fraction)).movePointRight(6);
    }

    private BudgetFilter parseBudget(String text) {
        String normalized = normalize(text);
        Matcher price = PRICE.matcher(normalized);
        if (!price.find()) return null;
        BigDecimal amount = priceValue(price);
        int end = price.end();
        if (price.find() && normalized.substring(end, price.start()).trim().equals("den")) {
            return new BudgetFilter(amount, priceValue(price));
        }
        if (normalized.contains("duoi") || normalized.contains("nho hon") || normalized.contains("thap hon") || normalized.contains("toi da") || normalized.contains("tro xuong")) {
            boolean exclusive = containsAnyKeyword(normalized, "duoi", "nho hon", "thap hon")
                    && !containsAnyKeyword(normalized, "toi da", "tro xuong");
            return new BudgetFilter(null, exclusive ? amount.subtract(BigDecimal.ONE) : amount);
        }
        if (normalized.contains("tren") || normalized.contains("tro len") || normalized.contains("lon hon") || normalized.contains("cao hon")
                || Pattern.compile("\\b(?:tu|hon)\\s+\\d").matcher(normalized).find()) {
            return new BudgetFilter(amount, null);
        }
        return new BudgetFilter(amount.subtract(BigDecimal.valueOf(100_000)), amount.add(BigDecimal.valueOf(100_000)));
    }

    private String lastProductQuestion(List<ChatTurn> history) {
        if (history == null) return "";
        return history.stream()
                .filter(turn -> turn != null && "user".equals(turn.getRole()) && turn.getContent() != null)
                .filter(turn -> {
                    ChatRole r = classifier.classify(turn.getContent());
                    return r == ChatRole.PRODUCT || r == ChatRole.STYLING;
                })
                .filter(turn -> hasSpecificProductType(normalize(turn.getContent())) || requestedGarment(turn.getContent()) != null)
                .reduce((first, second) -> second)
                .map(ChatTurn::getContent)
                .orElse("");
    }

    private String requestedGarment(String message) {
        String normalized = normalize(message);
        boolean hasTop = Pattern.compile("\\b(ao|polo|so mi|somi|thun|tshirt|khoac|phao)\\b").matcher(normalized).find();
        boolean hasBottom = Pattern.compile("\\b(quan|jeans|jean|kaki|khaki|short|shorts|dui)\\b").matcher(normalized).find();
        boolean hasAccessory = Pattern.compile("\\b(that lung|day nit|phu kien)\\b").matcher(normalized).find();
        if (hasTop && !hasBottom) return "TOP";
        if (hasBottom && !hasTop) return "BOTTOM";
        if (hasAccessory && !hasTop && !hasBottom) return "ACCESSORY";
        return null;
    }

    private boolean isTopProduct(String name, String category) {
        String text = normalize(name + " " + category);
        return (" " + text + " ").contains(" ao ") || text.contains("polo") || text.contains("so mi") || text.contains("thun") || text.contains("tshirt") || text.contains("khoac");
    }

    private boolean isBottomProduct(String name, String category) {
        String text = normalize(name + " " + category);
        return text.contains("quan") || text.contains("jean") || text.contains("kaki") || text.contains("khaki") || text.contains("short");
    }

    private boolean isAccessoryProduct(String name, String category) {
        String text = normalize(name + " " + category);
        return text.contains("that lung") || text.contains("phu kien");
    }

    private List<Map<String, Object>> selectStylingProducts(List<Map<String, Object>> candidates, String message, List<String> targetColors, BudgetFilter budget) {
        String normalized = normalize(message);
        boolean beachOccasion = normalized.contains("bien") || normalized.contains("du lich") || normalized.contains("mua he");
        boolean formalOccasion = normalized.contains("di lam") || normalized.contains("cong so") || normalized.contains("di tiec") || normalized.contains("dam cuoi") || normalized.contains("lich su") || normalized.contains("lich lam") || normalized.contains("chin chu");
        boolean casualOccasion = beachOccasion || normalized.contains("di choi") || normalized.contains("dao pho") || normalized.contains("cuoi tuan") || normalized.contains("nang dong") || normalized.contains("tre trung") || normalized.contains("thoai mai");
        List<String> requestedSubtypes = detectSubtypes(normalized);

        List<String> requestedTops = requestedSubtypes.stream()
                .filter(Set.of("POLO", "SO_MI", "THUN", "KHOAC")::contains).toList();
        List<String> requestedBottoms = requestedSubtypes.stream()
                .filter(Set.of("QUAN_AU", "JEANS", "SHORT", "KAKI")::contains).toList();
        List<Map<String, Object>> tops = candidates.stream()
                .filter(product -> isTopProduct((String) product.get("ten"), (String) product.get("danhMuc")))
                .filter(product -> matchesRequestedType(product, requestedTops))
                .sorted(Comparator.comparingInt(product -> stylingScore(product, formalOccasion, casualOccasion, beachOccasion, requestedSubtypes, targetColors)))
                .toList();
        List<Map<String, Object>> bottoms = candidates.stream()
                .filter(product -> isBottomProduct((String) product.get("ten"), (String) product.get("danhMuc")))
                .filter(product -> matchesRequestedType(product, requestedBottoms))
                .sorted(Comparator.comparingInt(product -> stylingScore(product, formalOccasion, casualOccasion, beachOccasion, requestedSubtypes, targetColors)))
                .toList();
        if (tops.isEmpty() || bottoms.isEmpty()) return List.of();
        if (budget != null) return outfitWithinBudget(tops, bottoms, budget);

        List<Map<String, Object>> selected = new ArrayList<>();
        int pairs = Math.min(3, Math.min(tops.size(), bottoms.size()));
        for (int index = 0; index < pairs; index++) {
            selected.add(tops.get(index));
            selected.add(bottoms.get(index));
        }
        return selected;
    }

    private boolean matchesRequestedType(Map<String, Object> product, List<String> types) {
        if (types.isEmpty()) return true;
        String text = normalize(product.get("ten") + " " + product.get("danhMuc"));
        return types.stream().anyMatch(type -> matchesSubtype(text, type));
    }

    // Pass only one compatible pair to Gemini so it cannot mix variants across budgets.
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> outfitWithinBudget(List<Map<String, Object>> tops,
                                                        List<Map<String, Object>> bottoms, BudgetFilter budget) {
        var bottomByPrice = new java.util.TreeMap<BigDecimal, Map<String, Object>>();
        for (var bottom : bottoms) {
            for (var variant : (List<Map<String, Object>>) bottom.get("bienTheDangBan")) {
                var item = new LinkedHashMap<>(bottom);
                item.put("bienTheDangBan", List.of(variant));
                bottomByPrice.putIfAbsent(decimalOrMax(variant.get("giaBanHienTai")), item);
            }
        }
        for (var top : tops) {
            for (var variant : (List<Map<String, Object>>) top.get("bienTheDangBan")) {
                BigDecimal price = decimalOrMax(variant.get("giaBanHienTai"));
                BigDecimal min = budget.min() == null ? BigDecimal.ZERO : budget.min().subtract(price);
                var bottom = bottomByPrice.ceilingEntry(min);
                if (bottom != null && budget.matches(price.add(bottom.getKey()))) {
                    top.put("bienTheDangBan", List.of(variant));
                    return List.of(top, bottom.getValue());
                }
            }
        }
        return List.of();
    }

    private int stylingScore(Map<String, Object> product, boolean formal, boolean casual, boolean beach, List<String> requestedSubtypes, List<String> targetColors) {
        String text = normalize(product.get("ten") + " " + product.get("danhMuc"));
        int score = 5;
        if (!requestedSubtypes.isEmpty()) {
            boolean matchesRequested = requestedSubtypes.stream().anyMatch(st -> matchesSubtype(text, st));
            if (matchesRequested) score -= 4;
        }
        if (!targetColors.isEmpty()) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> variants = (List<Map<String, Object>>) product.get("bienTheDangBan");
            if (variants != null && variants.stream().anyMatch(v -> v.get("mau") != null && matchesAnyColor(v.get("mau").toString(), targetColors))) {
                score -= 2;
            }
        }
        if (beach) {
            if (text.contains("short") || text.contains("hoa tiet") || text.contains("ngan tay") || text.contains("polo") || text.contains("tshirt")) score -= 2;
            if (text.contains("quan au") || text.contains("khoac") || text.contains("phao") || text.contains("dai tay")) score += 4;
        } else if (formal) {
            if (text.contains("so mi") || text.contains("quan au") || text.contains("polo")) score -= 2;
            if (text.contains("short") || text.contains("quan gio")) score += 4;
        } else if (casual) {
            if (text.contains("polo") || text.contains("short") || text.contains("jean") || text.contains("tshirt") || text.contains("quan dui")) score -= 2;
            if (text.contains("khoac") || text.contains("phao")) score += 2;
        }
        return score;
    }

    private boolean asksForCheapest(String message) {
        String normalized = normalize(message);
        return containsAnyKeyword(normalized,
                "re nhat", "re tien nhat", "it tien nhat", "gia thap nhat", "thap nhat", "gia tri nho nhat", "gia nho nhat",
                "gia mem nhat", "mem nhat", "cai re nhat", "mau re nhat", "gia re", "re tien", "it tien", "binh dan", "tiet kiem");
    }

    private boolean asksForMostExpensive(String message) {
        String normalized = normalize(message);
        return containsAnyKeyword(normalized,
                "dat nhat", "dat tien nhat", "nhieu tien nhat", "gia cao nhat", "cao nhat", "gia tri lon nhat", "gia lon nhat",
                "xin nhat", "cao cap nhat", "mac nhat", "dat tien");
    }

    private boolean asksForSizeAdvice(String message) {
        String normalized = normalize(message);
        return (" " + normalized + " ").contains(" size gi ") || normalized.contains("tu van size") ||
                normalized.contains("chon size") || normalized.contains("size nao hop") ||
                normalized.contains("mac size nao") || normalized.contains("size nao vua") ||
                hasBodyMeasurements(normalized);
    }

    private boolean hasBodyMeasurements(String normalized) {
        return WEIGHT_PATTERN.matcher(normalized).find() ||
                HEIGHT_CM_PATTERN.matcher(normalized).find() ||
                HEIGHT_M_PATTERN.matcher(normalized).find();
    }

    private String suggestSizeFromMeasurements(String message) {
        String normalized = normalize(message);
        Integer weight = null;
        Integer heightCm = null;

        Matcher wMatcher = WEIGHT_PATTERN.matcher(normalized);
        if (wMatcher.find()) {
            weight = Integer.parseInt(wMatcher.group(1));
        }
        Matcher hCmMatcher = HEIGHT_CM_PATTERN.matcher(normalized);
        if (hCmMatcher.find()) {
            String cmVal = hCmMatcher.group(1) != null ? hCmMatcher.group(1) : hCmMatcher.group(2);
            heightCm = Integer.parseInt(cmVal);
        } else {
            Matcher hMMatcher = HEIGHT_M_PATTERN.matcher(normalized);
            if (hMMatcher.find()) {
                String decimals = hMMatcher.group(1);
                heightCm = 100 + (decimals.length() == 1 ? Integer.parseInt(decimals) * 10 : Integer.parseInt(decimals));
            }
        }
        if (weight == null && heightCm == null) return null;

        boolean wantsBottom = "BOTTOM".equals(requestedGarment(message));
        String topSize;
        String bottomSize;
        int w = weight != null ? weight : (heightCm <= 165 ? 58 : heightCm <= 170 ? 65 : heightCm <= 175 ? 72 : 80);

        if (w < 60) {
            topSize = "S";
            bottomSize = "29";
        } else if (w <= 67) {
            topSize = "M";
            bottomSize = "30";
        } else if (w <= 74) {
            topSize = "L";
            bottomSize = "31 hoặc 32";
        } else if (w <= 82) {
            topSize = "XL";
            bottomSize = "32 hoặc 33";
        } else {
            topSize = "XXL";
            bottomSize = "33";
        }

        if (wantsBottom) {
            return "với số đo của bạn, mình gợi ý bạn chọn quần size " + bottomSize + " để tham khảo. Độ vừa còn tùy phom quần nhé.";
        }
        if ("TOP".equals(requestedGarment(message))) {
            return "với số đo của bạn, mình gợi ý bạn chọn áo size " + topSize + " để tham khảo. Độ vừa còn tùy phom từng mẫu nhé.";
        }
        return "với số đo của bạn, mình gợi ý bạn chọn áo size " + topSize + " hoặc quần size " + bottomSize + " để tham khảo. Độ vừa còn tùy phom từng mẫu nhé.";
    }

    private String renderSizeAdviceFallback(String message) {
        String suggestion = suggestSizeFromMeasurements(message);
        if (suggestion != null) {
            return "Dạ " + suggestion + " Bạn đang ngắm mẫu áo hay quần nào để mình kiểm tra tồn kho giúp bạn nhé?";
        }
        return "Dạ bạn cho mình xin chiều cao, cân nặng và dòng áo hoặc quần bạn đang quan tâm để mình tư vấn size chuẩn nhất cho bạn nha!";
    }

    private boolean asksForProductLink(String message) {
        String normalized = normalize(message);
        return normalized.contains("link") || normalized.contains("duong dan") ||
                normalized.contains("trang san pham") || normalized.contains("cho xem");
    }

    private String renderProductLinks(Object rawFacts, boolean cardsOnly) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> products = (List<Map<String, Object>>) rawFacts;
        StringBuilder answer = new StringBuilder(cardsOnly ? "" : "Dạ mình gửi bạn link các mẫu đang có sẵn tại shop nha:");
        for (Map<String, Object> product : products) {
            BigDecimal minPrice = cheapestPrice(product);
            answer.append("\n\n• ").append(product.get("ten"));
            if (minPrice.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) < 0) {
                answer.append(" — ").append(formatMoney(minPrice)).append("đ");
            }
            answer.append("\n/san-pham/").append(product.get("maSanPham"));
        }
        return answer.toString();
    }

    private BigDecimal cheapestPrice(Map<String, Object> product) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> variants = (List<Map<String, Object>>) product.get("bienTheDangBan");
        if (variants == null) return BigDecimal.valueOf(Long.MAX_VALUE);
        return variants.stream().map(variant -> decimalOrMax(variant.get("giaBanHienTai")))
                .min(BigDecimal::compareTo).orElse(BigDecimal.valueOf(Long.MAX_VALUE));
    }

    private BigDecimal decimalOrMax(Object value) {
        return value == null ? BigDecimal.valueOf(Long.MAX_VALUE) : new BigDecimal(value.toString());
    }

    private Map<String, Object> variantFact(ChiTietSanPhamResponse variant) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("mau", variant.getTenMau());
        fact.put("kichThuoc", variant.getTenKichThuoc());
        fact.put("giaBanHienTai", toWholeVnd(variant.getDonGia()));
        fact.put("giaGoc", toWholeVnd(variant.getGiaGoc()));
        fact.put("phanTramGiam", toWholeVnd(variant.getPhanTramGiam()));
        fact.put("tonKho", variant.getSoLuongTon());
        return fact;
    }

    private Map<String, Object> stylingVariantFact(ChiTietSanPhamResponse variant) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("mau", variant.getTenMau());
        fact.put("kichThuoc", variant.getTenKichThuoc());
        fact.put("giaBanHienTai", toWholeVnd(variant.getDonGia()));
        fact.put("tonKho", variant.getSoLuongTon());
        return fact;
    }

    private Long toWholeVnd(BigDecimal value) {
        return value == null ? null : value.longValue();
    }

    private Object promotionFacts(String message, List<ChatTurn> history) {
        LocalDateTime now = LocalDateTime.now();
        List<KhuyenMai> campaigns = khuyenMaiRepository.findActivePromotions(now);
        List<ChiTietKhuyenMai> active = chiTietKhuyenMaiRepository.findAllActivePromotions(now);
        List<GiamGia> vouchers = giamGiaRepository == null ? List.of() : giamGiaRepository.findAll().stream()
                .filter(v -> v.getSoLuong() == null || v.getSoLuong() > 0)
                .filter(v -> v.getNgayBatDau() == null || !v.getNgayBatDau().isAfter(now))
                .filter(v -> v.getNgayKetThuc() == null || !v.getNgayKetThuc().isBefore(now))
                .toList();

        if (campaigns.isEmpty() && vouchers.isEmpty()) return null;

        String normalizedMsg = normalize(message);
        boolean bestPromo = asksForMostExpensive(message) || containsAnyKeyword(normalizedMsg, "giam nhieu nhat", "giam sau nhat", "lon nhat", "tot nhat", "hoi nhat");
        boolean leastPromo = asksForCheapest(message) || containsAnyKeyword(normalizedMsg, "giam it nhat", "nho nhat");
        Set<String> terms = (bestPromo || leastPromo) ? Set.of() : terms(message);
        if (terms.isEmpty() && !bestPromo && !leastPromo && history != null && !history.isEmpty()) {
            String priorCodes = extractProductCodes(lastAssistantMessage(history) + " " + lastProductQuestion(history));
            if (!priorCodes.isBlank()) {
                terms = terms(priorCodes);
            }
        }
        Set<String> searchTerms = terms;
        List<Map<String, Object>> facts = campaigns.stream()
                .filter(campaign -> searchTerms.isEmpty() || searchTerms.stream().anyMatch(term -> normalize(campaign.getTenKhuyenMai()).contains(term)))
                .map(campaign -> {
                    Map<String, Object> fact = new LinkedHashMap<>();
                    fact.put("chuongTrinh", campaign.getTenKhuyenMai());
                    fact.put("batDau", campaign.getNgayBatDau());
                    fact.put("ketThuc", campaign.getNgayKetThuc());
                    return fact;
                }).collect(Collectors.toCollection(ArrayList::new));

        List<Map<String, Object>> productDeals = active.stream()
                .filter(detail -> detail.getKhuyenMai() != null && detail.getSanPham() != null)
                .filter(detail -> searchTerms.isEmpty() || searchTerms.stream().anyMatch(term ->
                        normalize(detail.getKhuyenMai().getTenKhuyenMai() + " " + detail.getSanPham().getTenSanPham()).contains(term)))
                .map(detail -> {
                    Map<String, Object> fact = new LinkedHashMap<>();
                    fact.put("chuongTrinh", detail.getKhuyenMai().getTenKhuyenMai());
                    fact.put("sanPham", detail.getSanPham().getTenSanPham());
                    fact.put("maSanPham", detail.getSanPham().getMaSanPham());
                    fact.put("phanTramGiam", detail.getSale());
                    fact.put("batDau", detail.getKhuyenMai().getNgayBatDau());
                    fact.put("ketThuc", detail.getKhuyenMai().getNgayKetThuc());
                    return fact;
                }).toList();
        facts.addAll(productDeals);

        List<GiamGia> namedVouchers = vouchers.stream()
                .filter(v -> v.getMaCode() != null && (" " + normalizedMsg + " ").contains(" " + normalize(v.getMaCode()) + " "))
                .toList();
        List<Map<String, Object>> voucherFacts = (namedVouchers.isEmpty() ? vouchers : namedVouchers).stream()
                .filter(v -> !namedVouchers.isEmpty() || searchTerms.isEmpty() || searchTerms.stream().anyMatch(term -> normalize(v.getMaCode()).contains(term)))
                .map(v -> {
                    Map<String, Object> fact = new LinkedHashMap<>();
                    fact.put("loai", "VOUCHER");
                    fact.put("maCode", v.getMaCode());
                    fact.put("giaTriGiam", v.getGiaTriGiam());
                    fact.put("loaiHinhGiamGia", v.getLoaiHinhGiamGia());
                    fact.put("donHangToiThieu", v.getDonHangToiThieu());
                    fact.put("soLuongCon", v.getSoLuong());
                    fact.put("ketThuc", v.getNgayKetThuc());
                    return fact;
                }).collect(Collectors.toCollection(ArrayList::new));

        if (!namedVouchers.isEmpty()) return voucherFacts;
        boolean asksVoucherOnly = containsAnyKeyword(normalizedMsg, "voucher", "ma giam", "code", "coupon", "ma nao");
        boolean asksProductPromoOnly = containsAnyKeyword(normalizedMsg, "san pham", "mau nao", "ao ", "quan ") && !asksVoucherOnly;
        if (bestPromo || leastPromo) {
            if (!productDeals.isEmpty() && !asksVoucherOnly) {
                Comparator<Map<String, Object>> dealCmp = Comparator.comparing(row -> decimalOrZero(row.get("phanTramGiam")));
                productDeals = productDeals.stream()
                        .sorted(bestPromo ? dealCmp.reversed() : dealCmp)
                        .limit(1)
                        .toList();
                facts.clear();
                facts.addAll(productDeals);
            } else if (asksVoucherOnly) {
                facts.clear();
            }
            if (!voucherFacts.isEmpty() && !asksProductPromoOnly) {
                Comparator<Map<String, Object>> voucherCmp = Comparator.comparing(row -> decimalOrZero(row.get("giaTriGiam")));
                voucherFacts = voucherFacts.stream()
                        .sorted(bestPromo ? voucherCmp.reversed() : voucherCmp)
                        .limit(1)
                        .collect(Collectors.toCollection(ArrayList::new));
            } else if (asksProductPromoOnly) {
                voucherFacts.clear();
            }
        }
        facts.addAll(voucherFacts);

        if (facts.isEmpty() && !searchTerms.isEmpty()) return null;
        return facts.isEmpty() ? null : facts;
    }

    private BigDecimal decimalOrZero(Object value) {
        return value == null ? BigDecimal.ZERO : new BigDecimal(value.toString());
    }

    private Object orderFacts(String message, List<ChatTurn> history, Optional<TaiKhoan> account) {
        String normalized = normalize(message);
        if (isGeneralTrackingQuestion(normalized)) {
            return Map.of("huongDan",
                    "Dạ để theo dõi đơn hàng tại Torano, bạn chỉ cần:\n\n" +
                    "• Bước 1: Đăng nhập tài khoản Torano trên website.\n" +
                    "• Bước 2: Mở mục Đơn hàng để xem chi tiết trạng thái vận chuyển và thanh toán.\n" +
                    "• Bước 3: Hoặc sau khi đăng nhập, bạn nhắn trực tiếp \"Kiểm tra đơn hàng của tôi\" ngay tại đây để mình tra cứu giúp bạn nha!");
        }
        if (asksForPersonalOrder(message)) {
            if (account.isEmpty()) return null;
            if (containsAnyKeyword(normalized, "don do", "don nay") && extractRequestedOrderNumber(normalized) == null) {
                Matcher previous = PREVIOUS_ORDER.matcher(lastAssistantMessage(history));
                if (!previous.find()) return Map.of("huongDan", "Bạn cho mình xin mã đơn hàng cần tra cứu nhé.");
                String code = previous.group(1);
                if (previous.find()) return Map.of("huongDan", "Bạn muốn kiểm tra đơn nào trong danh sách? Bạn gửi mã đơn giúp mình nhé.");
                normalized = "don " + normalize(code);
            }
            // The prior reply only identifies a candidate. Recheck ownership on every turn.
            List<DonHangResponse> orders = new ArrayList<>(donHangService.layLichSuDonHangCuaTaiKhoan(account.get().getMaTaiKhoan()));
            String specificOrderNum = extractRequestedOrderNumber(normalized);
            if (specificOrderNum != null) {
                orders = orders.stream()
                        .filter(order -> matchesOrderNumber(order, specificOrderNum))
                        .collect(Collectors.toCollection(ArrayList::new));
            } else {
                String requestedOrderStatus = detectRequestedOrderStatus(normalized);
                if (requestedOrderStatus != null) {
                    orders = orders.stream()
                            .filter(order -> order.getTrangThai() != null && requestedOrderStatus.equals(order.getTrangThai().name()))
                            .collect(Collectors.toCollection(ArrayList::new));
                }
                String requestedPayStatus = detectRequestedPaymentStatus(normalized);
                if (requestedPayStatus != null) {
                    orders = orders.stream()
                            .filter(order -> order.getTrangThaiThanhToan() != null && requestedPayStatus.equals(order.getTrangThaiThanhToan().name()))
                            .collect(Collectors.toCollection(ArrayList::new));
                }
                BudgetFilter budget = parseBudget(normalized);
                if (budget != null) {
                    orders = orders.stream()
                            .filter(order -> budget.matches(order.getThanhTien()))
                            .collect(Collectors.toCollection(ArrayList::new));
                }
                if (asksForMostExpensiveOrder(message)) {
                    orders.sort(Comparator.comparing((DonHangResponse o) -> o.getThanhTien() != null ? o.getThanhTien() : BigDecimal.ZERO).reversed());
                    orders = orders.stream().limit(1).collect(Collectors.toCollection(ArrayList::new));
                } else if (asksForCheapestOrder(message)) {
                    orders.sort(Comparator.comparing((DonHangResponse o) -> o.getThanhTien() != null ? o.getThanhTien() : BigDecimal.valueOf(Long.MAX_VALUE)));
                    orders = orders.stream().limit(1).collect(Collectors.toCollection(ArrayList::new));
                } else if (asksForLatestOrder(normalized)) {
                    orders.sort(Comparator.comparing((DonHangResponse o) -> o.getNgayLap() != null ? o.getNgayLap() : LocalDateTime.MIN).reversed());
                    orders = orders.stream().limit(1).collect(Collectors.toCollection(ArrayList::new));
                } else if (asksForOldestOrder(normalized)) {
                    orders.sort(Comparator.comparing((DonHangResponse o) -> o.getNgayLap() != null ? o.getNgayLap() : LocalDateTime.MAX));
                    orders = orders.stream().limit(1).collect(Collectors.toCollection(ArrayList::new));
                }
            }
            if (asksForOrderCountOrSum(normalized)) {
                BigDecimal totalSpent = orders.stream()
                        .filter(o -> o.getTrangThai() != com.quy.toranoshop.enums.TrangThaiDonHang.DA_HUY)
                        .map(o -> o.getThanhTien() != null ? o.getThanhTien() : BigDecimal.ZERO)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);
                return Map.of(
                        "thongKeDon", true,
                        "soLuongDon", orders.size(),
                        "tongChiTieu", totalSpent,
                        "danhSachDon", orders.stream().limit(5).map(this::toOrderFactMap).toList()
                );
            }
            return orders.stream()
                    .limit(8)
                    .map(this::toOrderFactMap)
                    .toList();
        }
        if (mentionsUnsupportedPolicy(message)) return null;
        List<Map<String, Object>> payment = phuongThucThanhToanRepository.findAll().stream().map(method -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("phuongThucThanhToan", method.getTenPhuongThucThanhToan());
            return row;
        }).toList();
        List<Map<String, Object>> shipping = phuongThucVanChuyenRepository.findAll().stream().map(method -> {
            Map<String, Object> row = new LinkedHashMap<>();
            row.put("phuongThucVanChuyen", method.getTenPhuongThucVanChuyen());
            row.put("phiVanChuyen", method.getPhiVanChuyen());
            return row;
        }).toList();
        Map<String, Object> facts = new LinkedHashMap<>();
        facts.put("phuongThucThanhToan", payment);
        facts.put("phuongThucVanChuyen", shipping);
        return facts;
    }

    private boolean asksForPersonalOrder(String message) {
        String text = normalize(message);
        if (isGeneralTrackingQuestion(text) || asksForExchangePolicy(message) || mentionsUnsupportedPolicy(message)) return false;
        return text.contains("cua toi") || text.contains("cua minh") || text.contains("cua em") ||
                text.contains("cua t") || text.contains("don t") || text.contains("don minh") ||
                text.contains("don cua") || text.contains("don toi") || text.contains("don do") ||
                text.contains("don nay") || text.contains("ma van don") || text.contains("o dau") ||
                text.contains("trang thai don") || text.contains("tra cuu don") || text.contains("theo doi don") ||
                text.contains("ma don") || text.contains("lich su don") || text.contains("kiem tra don") ||
                ORDER_CODE_PATTERN.matcher(text).find() ||
                asksForMostExpensiveOrder(message) || asksForCheapestOrder(message) ||
                asksForLatestOrder(text) || asksForOldestOrder(text) || asksForOrderCountOrSum(text) ||
                detectRequestedOrderStatus(text) != null || detectRequestedPaymentStatus(text) != null ||
                Pattern.compile("\\bdon\\s*(?:hang\\s*)?(?:so\\s*)?(?:ow\\d*\\s*0*|dh0*)?\\d+\\b").matcher(text).find();
    }

    private boolean asksForFitGuarantee(String message) {
        String text = normalize(message);
        return text.contains("dam bao") || text.contains("chac chan vua") || text.contains("cam ket vua") ||
                (text.contains("phu hop voi toi") && text.contains("khong"));
    }

    private boolean asksForDiscountDetails(String message) {
        String text = normalize(message);
        return text.contains("gia goc") || text.contains("gia sau giam") || text.contains("giam bao nhieu") ||
                text.contains("dang giam gia") || text.contains("co giam gia") || text.contains("phan tram");
    }

    private boolean isGeneralTrackingQuestion(String normalized) {
        boolean mentionsTracking = normalized.contains("theo doi don") ||
                normalized.contains("xem trang thai don") ||
                normalized.contains("kiem tra don") ||
                normalized.contains("tra cuu don");
        boolean asksHowOrSupport = normalized.contains("cach") ||
                normalized.contains("huong dan") ||
                normalized.contains("lam the nao") ||
                normalized.contains("nhu the nao") ||
                normalized.contains("the nao") ||
                normalized.contains("lam sao") ||
                normalized.contains("ho tro theo doi don") ||
                normalized.contains("co theo doi don");
        return mentionsTracking && asksHowOrSupport;
    }

    private boolean asksForProductDetails(String message) {
        // Keep “mẫu” (model) distinct from “màu” (color) before removing accents.
        String normalized = normalize(message.replaceAll("(?iu)\\bmẫu\\b", "san pham"));
        return (" " + normalized + " ").contains(" size gi ") || containsAnyKeyword(normalized,
                "chi tiet", "cu the", "chat lieu", "mo ta", "dac diem", "thong tin",
                "mau nao", "mau gi", "co mau", "con mau", "nhung mau", "mau khac",
                "size nao", "co size", "con size", "nhung size",
                "ton kho", "con bao nhieu", "so luong", "con hang khong", "con khong")
                || asksForDiscountDetails(message);
    }

    @SuppressWarnings("unchecked")
    private String renderComparison(Object facts, ProductSelection selection, boolean highest, boolean cardsOnly) {
        List<Map<String, Object>> products = (List<Map<String, Object>>) facts;
        StringBuilder answer = new StringBuilder();
        if (!cardsOnly && products.size() < selection.count()) {
            answer.append("Mình chỉ tìm được ").append(products.size()).append(" mẫu phù hợp trong số ")
                    .append(selection.count()).append(" mẫu bạn yêu cầu. ");
        }
        if (!cardsOnly && products.size() > 1) {
            answer.append("Mình so sánh ").append(products.size()).append(" mẫu còn hàng theo ")
                    .append(highest ? "giá cao nhất" : "giá thấp nhất").append(" của từng mẫu:");
        }
        for (var product : products) {
            var variants = (List<Map<String, Object>>) product.get("bienTheDangBan");
            BigDecimal price = cheapestPrice(product);
            answer.append("\n\n• ").append(product.get("ten")).append(" — ").append(formatMoney(price)).append("đ");
            String highlight = extractProductHighlight((String) product.get("moTa"));
            if (!highlight.isBlank()) answer.append("\n  ").append(highlight);
            var options = variants.stream()
                    .filter(v -> price.compareTo(decimalOrMax(v.get("giaBanHienTai"))) == 0)
                    .map(v -> (v.get("mau") == null ? "" : v.get("mau").toString())
                            + (v.get("kichThuoc") == null ? "" : " size " + v.get("kichThuoc")))
                    .map(String::trim).filter(option -> !option.isBlank()).distinct().limit(4).toList();
            if (!options.isEmpty()) answer.append("\n  ").append(String.join(", ", options));
            answer.append("\n  /san-pham/").append(product.get("maSanPham"));
        }
        if (cardsOnly) return answer.toString().strip();
        if (products.size() < 2) {
            return answer.append("\n\nBạn muốn đổi khoảng giá hoặc loại sản phẩm để mình tìm thêm mẫu so sánh không?").toString();
        }
        var first = products.get(0);
        var last = products.get(products.size() - 1);
        BigDecimal difference = cheapestPrice(first).subtract(cheapestPrice(last)).abs();
        if (difference.signum() == 0) {
            answer.append("\n\nCác mẫu đồng giá ở những lựa chọn trên. Bạn thích màu nào và thường mặc size gì?");
        } else {
            answer.append("\n\nNếu ưu tiên tiết kiệm, mình gợi ý ").append((highest ? last : first).get("ten"))
                    .append(", rẻ hơn ").append((highest ? first : last).get("ten"))
                    .append(" ").append(formatMoney(difference)).append("đ.");
        }
        return answer.toString();
    }

    private String renderProductFacts(Object rawFacts, String message, List<ChatTurn> history, boolean cardsOnly) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> products = (List<Map<String, Object>>) rawFacts;
        boolean cheapest = asksForCheapest(message);
        boolean mostExpensive = asksForMostExpensive(message);
        boolean wantsDetails = asksForProductDetails(message);
        boolean showColor = cheapest || mostExpensive || !detectColors(normalize(message)).isEmpty();
        String combinedContext = normalize(message + " " + recentUserContext(history, ChatRole.PRODUCT));
        String sizeAdvice = (asksForSizeAdvice(message) || hasBodyMeasurements(combinedContext))
                ? suggestSizeFromMeasurements(combinedContext) : null;

        StringBuilder answer = new StringBuilder();
        if (!cardsOnly && sizeAdvice != null && asksForSizeAdvice(message)) {
            answer.append("Dạ ").append(sizeAdvice).append("\n\n");
        }
        if (!cardsOnly) {
            if ((cheapest || mostExpensive) && products.size() > 1) {
                if (cheapestPrice(products.get(0)).compareTo(cheapestPrice(products.get(products.size() - 1))) == 0) {
                    answer.append("Các mẫu sau cùng có giá bán ").append(cheapest ? "thấp nhất" : "cao nhất").append(" hiện tại:");
                } else {
                    answer.append("Mình xếp các mẫu phù hợp theo giá ").append(cheapest ? "từ thấp đến cao:" : "từ cao đến thấp:");
                }
            } else if (cheapest) {
                answer.append("Dạ đây là sản phẩm có mức giá mềm nhất hiện tại:");
            } else if (mostExpensive) {
                answer.append("Dạ đây là sản phẩm có mức giá cao nhất hiện tại:");
            } else if (wantsDetails && products.size() == 1) {
                answer.append("Dạ mình gửi bạn thông tin chi tiết của sản phẩm nha:");
            } else {
                answer.append("Dạ mình lọc được các mẫu đang còn hàng phù hợp với yêu cầu của bạn nè:");
            }
        }

        for (Map<String, Object> product : products) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> variants = (List<Map<String, Object>>) product.get("bienTheDangBan");
            if (!wantsDetails) {
                BigDecimal minPrice = cheapestPrice(product);
                answer.append("\n\n• ").append(product.get("ten"));
                if (showColor) {
                    String colors = variants.stream()
                            .filter(v -> minPrice.compareTo(decimalOrMax(v.get("giaBanHienTai"))) == 0)
                            .map(v -> (String) v.get("mau")).filter(color -> color != null && !color.isBlank())
                            .distinct().collect(Collectors.joining(", "));
                    if (!colors.isBlank()) answer.append(" · Màu ").append(colors);
                }
                answer.append(" — Giá: ").append(formatMoney(minPrice)).append("đ · Còn hàng");
                if (product.get("maSanPham") != null) {
                    answer.append("\n  /san-pham/").append(product.get("maSanPham"));
                }
                continue;
            }

            answer.append("\n\n• ").append(product.get("ten"));
            String highlight = extractProductHighlight((String) product.get("moTa"));
            if (!highlight.isBlank()) {
                answer.append("\n  ✨ Đặc điểm: ").append(highlight);
            }

            if (variants.size() == 1 && (cheapest || mostExpensive)) {
                answer.append("\n  – ").append(formatVariant(variants.get(0))).append('.');
            } else {
                answer.append('\n').append(formatGroupedVariants(variants));
            }
            if (product.get("maSanPham") != null) {
                answer.append("\n  /san-pham/").append(product.get("maSanPham"));
            }
        }

        if (cardsOnly) return answer.toString().strip();
        if (!wantsDetails) {
            answer.append("\n\nBạn muốn xem chi tiết màu sắc, bảng size hay tồn kho của mẫu nào thì nhắn mình nhé! 😊");
        } else {
            answer.append("\n\nBạn ưng màu nào hoặc cần mình kiểm tra size phù hợp thì cứ nhắn mình nha! 😊");
        }
        return answer.toString();
    }

    private String formatGroupedVariants(List<Map<String, Object>> variants) {
        if (variants == null || variants.isEmpty()) return "";
        if (variants.size() <= 4) {
            return variants.stream()
                    .map(variant -> "  – " + formatVariant(variant))
                    .collect(Collectors.joining("\n"));
        }

        Map<String, List<Map<String, Object>>> byColor = new LinkedHashMap<>();
        for (Map<String, Object> v : variants) {
            String color = v.get("mau") != null ? v.get("mau").toString() : "Tiêu chuẩn";
            byColor.computeIfAbsent(color, k -> new ArrayList<>()).add(v);
        }

        List<String> lines = new ArrayList<>();
        int shownColors = 0;
        for (Map.Entry<String, List<Map<String, Object>>> entry : byColor.entrySet()) {
            if (shownColors >= 4) break;
            String color = entry.getKey();
            List<Map<String, Object>> colorVariants = entry.getValue();
            Map<String, Object> first = colorVariants.get(0);
            String sizes = colorVariants.stream()
                    .map(v -> v.get("kichThuoc") + " - tồn " + v.get("tonKho"))
                    .collect(Collectors.joining(", "));
            boolean hasDiscount = first.get("phanTramGiam") != null && new BigDecimal(first.get("phanTramGiam").toString()).signum() > 0;
            String discount = hasDiscount
                    ? " · giảm " + first.get("phanTramGiam") + "%" +
                      (first.get("giaGoc") != null ? ", giá gốc " + formatMoney(first.get("giaGoc")) + "đ" : "")
                    : "";
            lines.add("  – Màu " + color + ": Giá " + formatMoney(first.get("giaBanHienTai")) + "đ" + discount + " · Size: " + sizes);
            shownColors++;
        }
        if (byColor.size() > 4) {
            lines.add("  – Và còn " + (byColor.size() - 4) + " tông màu khác đang sẵn hàng.");
        }
        return String.join("\n", lines);
    }

    private String extractProductHighlight(String moTa) {
        if (moTa == null || moTa.isBlank()) return "";
        String cleaned = moTa.split("📌|📍|CHÍNH SÁCH|Hướng dẫn", 2)[0]
                .replaceAll("\\s+", " ")
                .trim();
        if (cleaned.isEmpty()) return "";
        return cleaned.length() <= 130 ? cleaned : cleaned.substring(0, 127).trim() + "...";
    }

    private String renderStylingFacts(Object rawFacts, String message, List<ChatTurn> history, boolean cardsOnly) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> products = (List<Map<String, Object>>) rawFacts;
        List<Map<String, Object>> tops = products.stream()
                .filter(product -> isTopProduct((String) product.get("ten"), (String) product.get("danhMuc")))
                .toList();
        List<Map<String, Object>> bottoms = products.stream()
                .filter(product -> isBottomProduct((String) product.get("ten"), (String) product.get("danhMuc")))
                .toList();

        String combinedContext = normalize(message + " " + recentUserContext(history, ChatRole.STYLING));
        boolean wantsDetails = asksForProductDetails(message);
        boolean wantsColors = wantsDetails || !detectColors(normalize(message)).isEmpty();
        String occasionNote = "gọn gàng, tôn dáng và thoải mái";
        if (combinedContext.contains("bien") || combinedContext.contains("du lich")) {
            occasionNote = "mát mẻ, phóng khoáng hợp đi chơi biển và du lịch";
        } else if (combinedContext.contains("di lam") || combinedContext.contains("cong so")
                || combinedContext.contains("gap doi tac") || combinedContext.contains("gap khach hang")) {
            occasionNote = "lịch sự, chỉn chu mặc đi làm công sở";
        } else if (combinedContext.contains("di choi") || combinedContext.contains("dao pho") || combinedContext.contains("cuoi tuan")) {
            occasionNote = "trẻ trung, năng động mặc đi chơi dạo phố";
        } else if (combinedContext.contains("di tiec") || combinedContext.contains("buoi tiec")
                || combinedContext.contains("hen ho") || combinedContext.contains("dam cuoi")) {
            occasionNote = "bảnh bao, nam tính và cuốn hút";
        }

        StringBuilder answer = new StringBuilder();
        if (!cardsOnly) {
            answer.append("Dạ mình gợi ý cho bạn bộ đồ ").append(occasionNote).append(" đang sẵn hàng tại Torano nha: ✨");
        }
        int outfits = Math.min(2, Math.min(tops.size(), bottoms.size()));
        if (outfits > 0) {
            for (int i = 0; i < outfits; i++) {
                Map<String, Object> top = tops.get(i);
                Map<String, Object> bottom = bottoms.get(i);
                answer.append("\n\n👔 Set ").append(i + 1).append(": ").append(top.get("ten")).append(" + ").append(bottom.get("ten"));
                appendStylingItemSummary(answer, "Áo", top, wantsDetails, wantsColors);
                appendStylingItemSummary(answer, "Quần", bottom, wantsDetails, wantsColors);
            }
            if (cardsOnly) return answer.toString().strip();
            answer.append("\n\nBạn ưng Set nào hoặc muốn xem chi tiết màu sắc, size của mẫu nào thì nhắn mình nhé! 😊");
            return answer.toString();
        }

        if (!tops.isEmpty() || !bottoms.isEmpty()) {
            Map<String, Object> item = !tops.isEmpty() ? tops.get(0) : bottoms.get(0);
            appendStylingItemSummary(answer, "Mẫu gợi ý", item, wantsDetails, wantsColors);
            if (cardsOnly) return answer.toString().strip();
            answer.append("\n\nBạn muốn xem chi tiết màu sắc và size của mẫu này thì nhắn mình nhé! 😊");
            return answer.toString();
        }
        return CONTACT_REPLY;
    }

    private void appendStylingItemSummary(StringBuilder answer, String label, Map<String, Object> product,
                                          boolean wantsDetails, boolean wantsColors) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> variants = (List<Map<String, Object>>) product.get("bienTheDangBan");
        Set<String> colors = new LinkedHashSet<>();
        Set<String> sizes = new LinkedHashSet<>();
        BigDecimal price = cheapestPrice(product);
        if (variants != null && (wantsDetails || wantsColors)) {
            for (Map<String, Object> v : variants) {
                if (v.get("mau") != null) colors.add(v.get("mau").toString());
                if (wantsDetails && v.get("kichThuoc") != null) sizes.add(v.get("kichThuoc").toString());
            }
        }
        answer.append("\n  • ").append(label).append(": ").append(product.get("ten"));
        if (price != null && price.compareTo(BigDecimal.valueOf(Long.MAX_VALUE)) < 0) {
            answer.append(" — ").append(formatMoney(price)).append("đ · Còn hàng");
        } else {
            answer.append(" · Còn hàng");
        }
        if (wantsColors && !colors.isEmpty()) {
            answer.append(" · Màu: ").append(colors.stream().limit(4).collect(Collectors.joining(", ")));
        }
        if (wantsDetails) {
            if (!sizes.isEmpty()) {
                answer.append(" · Size: ").append(sizes.stream().limit(5).collect(Collectors.joining(", ")));
            }
        }
        if (product.get("maSanPham") != null) {
            answer.append("\n  /san-pham/").append(product.get("maSanPham"));
        }
    }

    private String formatVariant(Map<String, Object> variant) {
        boolean hasDiscount = variant.get("phanTramGiam") != null && new BigDecimal(variant.get("phanTramGiam").toString()).signum() > 0;
        String discountInfo = hasDiscount
                ? " · giảm " + variant.get("phanTramGiam") + "%" +
                  (variant.get("giaGoc") != null ? ", giá gốc " + formatMoney(variant.get("giaGoc")) + "đ" : "")
                : "";
        return "Màu " + variant.get("mau") + " · size " + variant.get("kichThuoc") + " · Giá " +
                formatMoney(variant.get("giaBanHienTai")) + "đ" + discountInfo +
                " · tồn " + variant.get("tonKho");
    }

    private String renderPromotionFacts(Object rawFacts, String message, List<ChatTurn> history) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> rows = (List<Map<String, Object>>) rawFacts;
        String normalized = normalize(message);
        boolean bestPromo = asksForMostExpensive(message) || containsAnyKeyword(normalized, "giam nhieu nhat", "giam sau nhat", "lon nhat", "tot nhat", "hoi nhat");
        boolean leastPromo = asksForCheapest(message) || containsAnyKeyword(normalized, "giam it nhat", "nho nhat");
        boolean wantsDetails = bestPromo || leastPromo || asksForProductDetails(message) || normalized.contains("san pham") || normalized.contains("mau ") || normalized.contains("bao nhieu phan tram") || !detectSubtypes(normalized).isEmpty();

        List<Map<String, Object>> campaignRows = rows.stream()
                .filter(row -> !"VOUCHER".equals(row.get("loai")))
                .toList();
        List<Map<String, Object>> voucherRows = rows.stream()
                .filter(row -> "VOUCHER".equals(row.get("loai")))
                .toList();

        StringBuilder answer = new StringBuilder("Dạ hiện tại Torano đang có các chương trình ưu đãi và mã giảm giá sau nha: 🎉");

        if (!campaignRows.isEmpty()) {
            Map<String, List<Map<String, Object>>> grouped = campaignRows.stream().collect(Collectors.groupingBy(
                    row -> row.get("chuongTrinh").toString(), LinkedHashMap::new, Collectors.toList()));
            grouped.forEach((name, offers) -> {
                Map<String, Object> campaign = offers.get(0);
                answer.append("\n\n🔥 ").append(name)
                        .append(" — áp dụng từ ").append(formatDate(campaign.get("batDau")))
                        .append(" đến ").append(formatDate(campaign.get("ketThuc")));
                if (wantsDetails) {
                    offers.stream().filter(offer -> offer.get("sanPham") != null).limit(6).forEach(offer -> {
                        answer.append("\n  • ").append(offer.get("sanPham"));
                        if (offer.get("phanTramGiam") != null) {
                            answer.append(": giảm ").append(formatPercentage(offer.get("phanTramGiam"))).append('%');
                        }
                    });
                }
            });
        }

        if (!voucherRows.isEmpty()) {
            Matcher order = ORDER_AMOUNT.matcher(normalized);
            Matcher price = PRICE.matcher(normalized);
            BigDecimal orderTotal = order.find() && price.region(order.end(), normalized.length()).lookingAt()
                    ? priceValue(price) : null;
            answer.append("\n\n🎟️ Mã giảm giá khi thanh toán:");
            voucherRows.stream().limit(6).forEach(v -> {
                String discountText = v.get("loaiHinhGiamGia") == LoaiHinhGiamGia.PHAN_TRAM
                        ? "Giảm " + formatPercentage(v.get("giaTriGiam")) + "%"
                        : "Giảm " + formatMoney(v.get("giaTriGiam")) + "đ";
                answer.append("\n  • Mã ").append(v.get("maCode")).append(": ").append(discountText);
                if (v.get("donHangToiThieu") != null && new BigDecimal(v.get("donHangToiThieu").toString()).signum() > 0) {
                    answer.append(" · Đơn tối thiểu: ").append(formatMoney(v.get("donHangToiThieu"))).append("đ");
                }
                if (v.get("ketThuc") != null) {
                    answer.append(" · HSD: ").append(formatDate(v.get("ketThuc")));
                }
                if (v.get("soLuongCon") != null) {
                    answer.append(" · Còn ").append(v.get("soLuongCon")).append(" lượt");
                }
                if (orderTotal != null && v.get("donHangToiThieu") != null) {
                    BigDecimal minimum = decimalOrZero(v.get("donHangToiThieu"));
                    answer.append("\n    Đơn ").append(formatMoney(orderTotal)).append("đ");
                    if (orderTotal.compareTo(minimum) < 0) {
                        answer.append(" chưa đủ điều kiện, cần thêm ").append(formatMoney(minimum.subtract(orderTotal))).append("đ.");
                    } else {
                        answer.append(" đã đạt mức tối thiểu.");
                    }
                }
            });
        }

        answer.append("\n\nBạn muốn xem các mẫu đang được giảm giá thuộc dòng áo hay quần nào thì nhắn mình lọc ngay nha! 😊");
        return answer.toString();
    }

    private ChatbotResponse renderOrderFacts(Object rawFacts, String message, ChatRole role) {
        if (rawFacts instanceof List<?> rows) {
            String normalized = normalize(message);
            String intro;
            if (asksForMostExpensiveOrder(message)) {
                intro = "Dạ đây là đơn hàng có giá trị cao nhất của bạn tại Torano nè: 📦";
            } else if (asksForCheapestOrder(message)) {
                intro = "Dạ đây là đơn hàng có giá trị thấp nhất của bạn tại Torano nè: 📦";
            } else if (asksForLatestOrder(normalized)) {
                intro = "Dạ đây là đơn hàng mới nhất của bạn tại Torano nè: 📦";
            } else if (asksForOldestOrder(normalized)) {
                intro = "Dạ đây là đơn hàng đầu tiên của bạn tại Torano nè: 📦";
            } else if (rows.size() == 1) {
                intro = "Dạ mình gửi thông tin đơn hàng bạn cần tìm tại Torano nè: 📦";
            } else {
                intro = "Dạ mình gửi thông tin các đơn hàng gần đây của bạn tại Torano nè: 📦";
            }
            StringBuilder answer = new StringBuilder(intro);
            for (Object item : rows) {
                @SuppressWarnings("unchecked")
                Map<String, Object> order = (Map<String, Object>) item;
                answer.append("\n\n• Đơn #").append(order.get("maDon"))
                        .append(" — ").append(formatOrderStatus(order.get("trangThai")))
                        .append(" · ").append(formatPaymentStatus(order.get("trangThaiThanhToan")))
                        .append(" · Tổng: ").append(formatMoney(order.get("tongTien"))).append("đ");
                if (order.get("ngayDat") != null) {
                    answer.append(" · Ngày đặt: ").append(formatDateTime(order.get("ngayDat")));
                }
            }
            return new ChatbotResponse(answer.toString(), role, false);
        }
        @SuppressWarnings("unchecked")
        Map<String, Object> facts = (Map<String, Object>) rawFacts;
        if (Boolean.TRUE.equals(facts.get("thongKeDon"))) {
            int count = ((Number) facts.get("soLuongDon")).intValue();
            BigDecimal totalSpent = (BigDecimal) facts.get("tongChiTieu");
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> orders = (List<Map<String, Object>>) facts.get("danhSachDon");
            StringBuilder answer = new StringBuilder("Dạ hiện tại tài khoản của bạn có tổng cộng ")
                    .append(count).append(" đơn hàng");
            if (totalSpent != null && totalSpent.signum() > 0) {
                answer.append(" với tổng giá trị các đơn hợp lệ là ").append(formatMoney(totalSpent)).append("đ");
            }
            answer.append(" nha: 📦");
            if (orders != null) {
                for (Map<String, Object> order : orders) {
                    answer.append("\n\n• Đơn #").append(order.get("maDon"))
                            .append(" — ").append(formatOrderStatus(order.get("trangThai")))
                            .append(" · ").append(formatPaymentStatus(order.get("trangThaiThanhToan")))
                            .append(" · Tổng: ").append(formatMoney(order.get("tongTien"))).append("đ");
                    if (order.get("ngayDat") != null) {
                        answer.append(" · Ngày đặt: ").append(formatDateTime(order.get("ngayDat")));
                    }
                }
            }
            return new ChatbotResponse(answer.toString(), role, false);
        }
        if (facts.containsKey("huongDan")) {
            return new ChatbotResponse(facts.get("huongDan").toString(), role, false);
        }
        String normalized = normalize(message);
        boolean asksPayment = containsAnyKeyword(normalized, "thanh toan", "chuyen khoan", "cod", "vnpay");
        boolean asksShipping = containsAnyKeyword(normalized, "ship", "van chuyen", "giao hang");
        boolean showPayment = asksPayment || !asksShipping;
        boolean showShipping = !asksPayment || (asksShipping && (!normalized.contains("cod")
                || containsAnyKeyword(normalized, "phi", "gia ship", "hinh thuc", "phuong thuc")));

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> payment = (List<Map<String, Object>>) facts.get("phuongThucThanhToan");
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> shipping = (List<Map<String, Object>>) facts.get("phuongThucVanChuyen");

        StringBuilder answer = new StringBuilder();
        if (showPayment && payment != null && !payment.isEmpty()) {
            answer.append("Dạ các phương thức thanh toán tại Torano gồm:");
            payment.forEach(row -> answer.append("\n• ").append(row.get("phuongThucThanhToan")));
        }
        if (showShipping && shipping != null && !shipping.isEmpty()) {
            if (!answer.isEmpty()) answer.append("\n\n");
            answer.append("Dạ các hình thức vận chuyển và phí giao hàng tại Torano gồm:");
            shipping.forEach(row -> answer.append("\n• ").append(row.get("phuongThucVanChuyen"))
                    .append(" — Phí ship: ").append(formatMoney(row.get("phiVanChuyen"))).append("đ"));
        }
        if (answer.isEmpty()) return new ChatbotResponse(CONTACT_REPLY, role, false, CONTACT_URL);
        return new ChatbotResponse(answer.toString().trim(), role, false);
    }

    private boolean asksForExchangePolicy(String message) {
        String text = normalize(message);
        return text.contains("doi tra") || text.contains("doi hang") || text.contains("doi size") ||
                text.contains("doi mau") || text.contains("chinh sach doi") ||
                text.contains("bi loi") || text.contains("hang loi") || text.contains("san pham loi");
    }

    private String extractRequestedOrderNumber(String normalized) {
        Matcher m = ORDER_CODE_PATTERN.matcher(normalized);
        if (m.find()) return m.group(1);
        Matcher m2 = Pattern.compile("\\bdon\\s*(?:hang\\s*)?(?:so\\s*)?(\\d+)\\b").matcher(normalized);
        if (m2.find()) return m2.group(1);
        return null;
    }

    private boolean matchesOrderNumber(DonHangResponse order, String numberStr) {
        if (order.getMaDonHang() != null && order.getMaDonHang().toString().equals(numberStr)) return true;
        if (order.getMaDonHangCode() != null) {
            String code = order.getMaDonHangCode();
            String tail = code.contains("-") ? code.substring(code.lastIndexOf('-') + 1) : code;
            String digits = tail.replaceAll("\\D+", "").replaceFirst("^0+", "");
            return digits.equals(numberStr.replaceFirst("^0+", ""));
        }
        return false;
    }

    private Map<String, Object> toOrderFactMap(DonHangResponse order) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("maDon", order.getMaDonHangCode() != null ? order.getMaDonHangCode() : order.getMaDonHang());
        fact.put("ngayDat", order.getNgayLap());
        fact.put("trangThai", order.getTrangThai());
        fact.put("trangThaiThanhToan", order.getTrangThaiThanhToan());
        fact.put("tongTien", order.getThanhTien());
        fact.put("vanChuyen", order.getTenPhuongThucVanChuyen());
        fact.put("thanhToan", order.getTenPhuongThucThanhToan());
        return fact;
    }

    private boolean asksForOrderCountOrSum(String normalized) {
        return containsAnyKeyword(normalized,
                "bao nhieu don", "may don", "tong so don", "tong tien don", "tong chi tieu", "da mua bao nhieu");
    }

    private boolean asksForMostExpensiveOrder(String message) {
        String normalized = normalize(message);
        return asksForMostExpensive(message) || containsAnyKeyword(normalized,
                "lon nhat", "to nhat", "gia tri cao nhat", "nhieu tien nhat");
    }

    private boolean asksForCheapestOrder(String message) {
        String normalized = normalize(message);
        return asksForCheapest(message) || containsAnyKeyword(normalized,
                "nho nhat", "be nhat", "gia tri thap nhat", "it tien nhat");
    }

    private boolean asksForLatestOrder(String normalized) {
        return containsAnyKeyword(normalized,
                "moi nhat", "gan nhat", "vua dat", "moi dat", "cuoi cung", "gan day nhat");
    }

    private boolean asksForOldestOrder(String normalized) {
        return containsAnyKeyword(normalized,
                "cu nhat", "dau tien", "lau nhat", "som nhat");
    }

    private String detectRequestedOrderStatus(String normalized) {
        if (containsAnyKeyword(normalized, "da huy", "bi huy", "don huy")) return "DA_HUY";
        if (containsAnyKeyword(normalized, "dang giao", "dang van chuyen", "dang ship")) return "DANG_GIAO";
        if (containsAnyKeyword(normalized, "hoan thanh", "giao thanh cong", "da giao", "da nhan")) return "HOAN_THANH";
        if (containsAnyKeyword(normalized, "cho xac nhan", "chua xac nhan")) return "CHO_XAC_NHAN";
        if (containsAnyKeyword(normalized, "dang chuan bi", "dang xu ly")) return "DANG_XU_LY";
        return null;
    }

    private String detectRequestedPaymentStatus(String normalized) {
        if (containsAnyKeyword(normalized, "chua thanh toan", "chua tra tien")) return "CHUA_THANH_TOAN";
        if (containsAnyKeyword(normalized, "da thanh toan", "da tra tien")) return "DA_THANH_TOAN";
        if (containsAnyKeyword(normalized, "da hoan tien", "hoan tien")) return "HOAN_TIEN";
        return null;
    }

    private String renderExchangePolicy() {
        return "Dạ Torano hỗ trợ đổi hàng trong vòng 7 ngày kể từ khi nhận hàng với các thông tin sau nha:\n\n" +
                "• Trường hợp hỗ trợ: Mặc không vừa size, muốn đổi sang mẫu hoặc màu khác, hoặc sản phẩm lỗi từ nhà sản xuất.\n" +
                "• Điều kiện đổi: Sản phẩm còn nguyên tem mác, chưa qua sử dụng hay giặt tẩy.\n" +
                "• Lưu ý: Bạn nhớ quay video mở hộp hàng để được hỗ trợ giải quyết nhanh nhất nhé!";
    }

    private String formatMoney(Object value) {
        if (value == null) return "chưa có dữ liệu giá";
        return java.text.NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN"))
                .format(new BigDecimal(value.toString()).longValue());
    }

    private String formatPercentage(Object value) {
        if (value == null) return "0";
        return new BigDecimal(value.toString()).stripTrailingZeros().toPlainString();
    }

    private String formatDate(Object value) {
        if (value instanceof LocalDateTime dt) return dt.format(DATE_FMT);
        return value != null ? value.toString() : "";
    }

    private String formatDateTime(Object value) {
        if (value instanceof LocalDateTime dt) return dt.format(DATETIME_FMT);
        return value != null ? value.toString() : "";
    }

    private String formatOrderStatus(Object status) {
        if (status == null) return "Chưa có dữ liệu";
        return switch (status.toString()) {
            case "CHO_XAC_NHAN" -> "Chờ xác nhận";
            case "DANG_XU_LY" -> "Đang chuẩn bị hàng";
            case "DANG_GIAO" -> "Đang giao hàng";
            case "HOAN_THANH" -> "Giao thành công";
            case "DA_HUY" -> "Đã hủy";
            default -> "Chưa có dữ liệu";
        };
    }

    private String formatPaymentStatus(Object status) {
        if (status == null) return "Chưa có dữ liệu";
        return switch (status.toString()) {
            case "CHUA_THANH_TOAN" -> "Chưa thanh toán";
            case "DA_THANH_TOAN" -> "Đã thanh toán";
            case "HOAN_TIEN" -> "Đã hoàn tiền";
            default -> "Chưa có dữ liệu";
        };
    }

    private boolean mentionsUnsupportedPolicy(String message) {
        String text = normalize(message);
        return text.contains("hoan tien") ||
                (text.contains("chinh sach") && !asksForExchangePolicy(message)) ||
                text.contains("bao hanh") || text.contains("bao lau") || text.contains("bao gio nhan") ||
                text.contains("khi nao nhan") || text.contains("thoi gian giao");
    }

    private Set<String> terms(String message) {
        String cleaned = normalize(message).replaceAll("\\b(so sanh|doi chieu|khac nhau|tot nhat|hai|bon|chiec)\\b", " ");
        cleaned = cleaned.replaceAll("\\b(gia tri|gia lon nhat|gia nho nhat|lon nhat|nho nhat|cua hang|nao)\\b", " ");
        cleaned = PRICE.matcher(cleaned).replaceAll(" ");
        cleaned = WEIGHT_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = HEIGHT_CM_PATTERN.matcher(cleaned).replaceAll(" ");
        cleaned = HEIGHT_M_PATTERN.matcher(cleaned).replaceAll(" ");
        String[] words = cleaned.replaceAll("\\s+", " ").trim().split(" ");
        return java.util.Arrays.stream(words)
                .filter(word -> word.length() > 2 && !STOP_WORDS.contains(word))
                .collect(Collectors.toSet());
    }

    private String normalize(String text) {
        if (text == null) return "";
        return WORDS.matcher(Normalizer.normalize(THOUSANDS_SEPARATOR.matcher(text).replaceAll(""), Normalizer.Form.NFD)
                        .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).replace('đ', 'd'))
                .replaceAll(" ").replaceAll("\\s+", " ").trim();
    }

    private String truncate(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max);
    }
}
