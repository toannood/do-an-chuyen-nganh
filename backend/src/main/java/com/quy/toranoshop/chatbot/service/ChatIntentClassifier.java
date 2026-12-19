package com.quy.toranoshop.chatbot.service;

import com.quy.toranoshop.chatbot.dto.ChatbotRequest.ChatTurn;
import com.quy.toranoshop.chatbot.model.ChatRole;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

@Component
public class ChatIntentClassifier {

    private static final Pattern PRODUCT_CODE = Pattern.compile(
            "\\b(?:hstp|hstb|hatb|hsts|habf|habt|habi|gwcw|gwbw|gabj|hssb|gsbw|fsbk|gwcp|gwcf|gwcu|gaal|hsbk)\\d+\\b");
    private static final Pattern VOUCHER_CODE = Pattern.compile(
            "\\b(?:torano|giam)\\d+[a-z]*\\b|\\bma [a-z][a-z0-9]*\\d[a-z0-9]* (?:dung|ap dung) cho don\\b");
    private static final Pattern ORDER_CODE = Pattern.compile("\\b(?:dh\\d+|ow[01]\\d*|don (?:so )?\\d+)\\b");
    private static final Pattern BUDGET = Pattern.compile("\\b(?:duoi|tren|khoang|tam) \\d");
    private static final Pattern MEASUREMENTS = Pattern.compile("\\b(?:\\d{2,3}kg|1?m[4-9]\\d?|size(?:xxl|xl|l|m|s|\\d{2}))\\b");

    public ChatRole classify(String message) {
        String normalized = normalize(message);
        if (normalized.isBlank()) return ChatRole.OUT_OF_SCOPE;
        if (isExplicitlyOutOfScope(normalized)) return ChatRole.OUT_OF_SCOPE;

        if (containsAny(normalized,
                "phoi", "mix do", "mac voi", "ket hop", "outfit", "bo do", "bo quan ao",
                "phong cach", "goi y mac", "mac gi", "set do", "mac di")
                || (containsAny(normalized, "hop voi") && !containsAny(normalized, "phu hop voi toi"))) {
            return ChatRole.STYLING;
        }
        if (VOUCHER_CODE.matcher(normalized).find()) return ChatRole.PROMOTION;
        if (containsAny(normalized,
                "khuyen mai", "voucher", "coupon", "ma giam", "ma nao", "uu dai",
                "giam gia", "sale", "deal", "ap ma", "dung ma", "ap dung ma",
                "code giam", "ma nay", "ma do", "code nay", "chuong trinh giam", "dang sale", "dang giam",
                "giam bao nhieu", "phan tram", "chuong trinh")) {
            if ((PRODUCT_CODE.matcher(normalized).find()
                    || containsAny(normalized, "gia goc", "gia sau giam", "ao nay", "quan nay", "san pham nay"))
                    && !containsAny(normalized, "chuong trinh", "voucher", "coupon", "ma giam", "code", "uu dai")) {
                return ChatRole.PRODUCT;
            }
            return ChatRole.PROMOTION;
        }
        if (ORDER_CODE.matcher(normalized).find() || containsAny(normalized,
                "tra cuu don", "trang thai don", "lich su don", "ma don", "don hang", "don cua", "don t", "don minh", "don toi", "don do", "don nay",
                "don o dau", "dat hang", "vua dat", "theo doi", "giao hang", "van chuyen",
                "thanh toan", "nhan hang", "doi tra", "doi hang", "hoan tien", "ship", "phi ship",
                "ma van don", "bao gio nhan", "khi nao nhan", "bao lau", "dang giao", "giao chua",
                "cod", "chinh sach", "doi size", "doi mau", "bi loi", "hang loi", "san pham loi", "bao hanh", "chuyen khoan", "vnpay", "kiem tra don",
                "don dat nhat", "don re nhat", "don moi nhat", "don cu nhat", "don gan nhat", "don dau tien", "don da huy", "don bi huy", "don hoan thanh")) {
            return ChatRole.ORDER;
        }
        if (containsAny(normalized, "di lam", "cong so", "di choi", "dao pho", "hen ho",
                "cuoi tuan", "di tiec", "dam cuoi", "du lich", "di bien")
                && !containsAny(normalized, "gia", "bao nhieu tien", "size", "kich thuoc", "con hang", "ton kho", "chat lieu")) {
            return ChatRole.STYLING;
        }
        if (PRODUCT_CODE.matcher(normalized).find() || MEASUREMENTS.matcher(normalized).find() || containsAny(normalized,
                "san pham", "ao", "quan", "polo", "so mi", "somi", "thun", "tshirt", "t shirt", "phong",
                "jean", "jeans", "quan bo", "kaki", "khaki", "dui", "quan tay", "quan vai", "quan gio",
                "short", "shorts", "quan dui", "quan ngo", "khoac", "phao", "that lung", "day nit", "phu kien",
                "size", "kich thuoc", "mau", "gia", "ton kho", "con hang", "chat lieu", "tu van",
                "bao nhieu tien", "co mau", "co size", "mau khac", "cao", "nang", "kg",
                "tim do", "mua do", "xem do", "chon do", "quan ao", "trang phuc", "dam bao", "phu hop voi toi", "hop voi toi")) {
            return ChatRole.PRODUCT;
        }
        if (BUDGET.matcher(normalized).find() || containsAny(normalized,
                "re nhat", "re tien", "it tien", "thap nhat", "mem nhat", "binh dan", "tiet kiem",
                "dat nhat", "dat tien", "nhieu tien", "cao nhat", "cao cap", "xin nhat",
                "mau nao", "size nao", "cai nay", "mau nay", "mau do", "no con", "cai re nhat",
                "shop ban gi", "co do gi", "co mau gi", "goi y do", "tu van do")) {
            return ChatRole.PRODUCT;
        }
        return ChatRole.OUT_OF_SCOPE;
    }

    public ChatRole classify(String message, List<ChatTurn> history) {
        String normalized = normalize(message);
        if (isExplicitlyOutOfScope(normalized)) return ChatRole.OUT_OF_SCOPE;
        ChatRole current = classify(message);
        if (history == null || history.isEmpty()) return current;
        // A preference given in response to the stylist is part of the outfit request.
        boolean stylingPreference = current == ChatRole.PRODUCT
                && containsAny(normalized, "mau", "nang dong", "polo", "so mi", "thun", "kaki", "jean", "jeans")
                && !containsAny(normalized, "gia", "size", "con hang", "ton kho", "chat lieu", "link", "chi tiet",
                        "mau nay", "mau nao", "mau khac", "tim", "mua", "xem")
                && !PRODUCT_CODE.matcher(normalized).find();
        if (current != ChatRole.OUT_OF_SCOPE && !stylingPreference) return current;
        boolean contextualFollowUp = stylingPreference || normalized.equals("bao nhieu")
                || containsAny(normalized,
                "re nhat", "re tien", "it tien", "thap nhat", "mem nhat", "dat nhat", "dat tien", "nhieu tien", "cao nhat",
                "cai nao", "mau nao", "size nao", "cai nay", "cai do", "mau nay", "mau do",
                "mau thu", "so thu", "ma nay", "ma do", "don do", "don nay", "don o dau",
                "no con", "con khong", "con mau", "con size", "con bao nhieu", "gia bao nhieu", "bao nhieu tien",
                "link", "duong dan", "cho xem", "gui minh xem", "gui t xem", "gui toi xem", "gui minh",
                "xem thu", "xem mau", "ap dung sao", "dung duoc khong",
                "them nua", "mau khac", "mau nua", "cu the hon", "chi tiet hon", "noi ro hon",
                "chi tiet", "cu the", "set 1", "set 2", "mau 1", "mau 2", "so 1", "so 2", "dau tien", "thu hai",
                "duoc do", "lay cai", "chon cai", "lich su", "lich lam", "chin chu", "banh bao",
                "tre trung", "nang dong", "thoai mai", "mat me", "gon gang", "toi gian", "ca tinh", "phong khoang",
                "mau sang", "tong sang", "mau toi", "tong toi", "mau tram", "tong tram",
                "den", "trang", "xanh", "navy", "xam", "nau", "be", "kem", "reu", "hong",
                "ngan tay", "dai tay", "hoa tiet", "tron", "co co", "khong co");
        if (!contextualFollowUp) return current;
        for (int i = history.size() - 1; i >= 0; i--) {
            ChatTurn turn = history.get(i);
            if (turn == null || !"user".equals(turn.getRole())) continue;
            ChatRole previous = classify(turn.getContent());
            if (previous == ChatRole.OUT_OF_SCOPE) continue;
            if (stylingPreference && previous != ChatRole.STYLING) return current;
            return previous;
        }
        return current;
    }

    private boolean isExplicitlyOutOfScope(String normalized) {
        return containsAny(normalized,
                "doanh thu", "doang thu", "doanh so", "loi nhuan", "lai suat", "bao cao",
                "thong ke ban hang", "thong ke doanh", "tong doanh", "ban duoc bao nhieu",
                "nhan vien", "cskh", "hotline", "cham soc khach hang", "danh sach khach hang", "so luong khach",
                "bao nhieu khach", "bao nhieu nguoi", "so luong tai khoan", "mat khau",
                "admin", "quan tri", "co so du lieu", "database", "mysql", "api key", "ma nguon", "source code",
                "thoi tiet", "nhiet do", "gia vang", "gia xang", "ty gia", "chung khoan", "bitcoin",
                "bong da", "xo so", "tin tuc", "chinh tri", "giai toan", "viet code", "lap trinh",
                "nau an", "thu do", "dan so", "gia dinh");
    }

    private boolean containsAny(String text, String... keywords) {
        String padded = " " + text + " ";
        for (String keyword : keywords) {
            if (padded.contains(" " + keyword + " ")) return true;
        }
        return false;
    }

    private String normalize(String text) {
        if (text == null) return "";
        return Normalizer.normalize(text, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .replaceAll("[^a-z0-9 ]", " ")
                .replaceAll("\\s+", " ")
                .trim();
    }
}
