package com.quy.toranoshop.chatbot.service;

import com.quy.toranoshop.chatbot.dto.ChatbotRequest.ChatTurn;
import com.quy.toranoshop.chatbot.model.ChatRole;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class ChatIntentClassifier {

    public ChatRole classify(String message) {
        String normalized = normalize(message);
        if (normalized.isBlank()) return ChatRole.OUT_OF_SCOPE;

        if (containsAny(normalized, "phoi", "mix do", "mac voi", "ket hop", "outfit", "bo do", "phong cach", "di lam", "cong so", "di choi", "dao pho", "hen ho", "cuoi tuan", "di tiec", "di dam cuoi", "di du lich", "goi y mac", "mac gi", "set do", "phong cach nao")) {
            return ChatRole.STYLING;
        }
        if (containsAny(normalized, "khuyen mai", "voucher", "coupon", "ma giam", "ma nao", "uu dai", "giam gia", "sale", "deal", "ap ma", "dung ma", "ap dung ma", "code giam", "ma nay", "ma do", "code nay")) {
            return ChatRole.PROMOTION;
        }
        if (containsAny(normalized, "don hang", "don cua", "don t", "don minh", "don toi", "don do", "don nay", "don o dau", "dat hang", "vua dat", "theo doi", "giao hang", "van chuyen", "thanh toan", "doi tra", "hoan tien", "ship", "phi ship", "ma van don", "bao gio nhan", "khi nao nhan", "dang giao", "giao chua", "cod")) {
            return ChatRole.ORDER;
        }
        if (containsAny(normalized, "san pham", "ao ", "quan ", "polo", "so mi", "size", "kich thuoc", "mau", "gia", "ton kho", "con hang", "chat lieu", "tu van", "bao nhieu tien", "co mau", "co size", "mau khac")) {
            return ChatRole.PRODUCT;
        }
        if (containsAny(normalized, "re nhat", "gia thap nhat", "gia mem nhat", "mau nao", "size nao", "cai nay", "mau nay", "mau do", "no con", "cai re nhat")) {
            return ChatRole.PRODUCT;
        }
        return ChatRole.OUT_OF_SCOPE;
    }

    public ChatRole classify(String message, List<ChatTurn> history) {
        ChatRole current = classify(message);
        if (current != ChatRole.OUT_OF_SCOPE || history == null || history.isEmpty()) return current;
        String normalized = normalize(message);
        boolean contextualFollowUp = containsAny(normalized, "re nhat", "gia thap nhat", "gia mem nhat", "cai nao", "mau nao", "size nao", "cai nay", "cai do", "mau nay", "mau do", "mau thu", "so thu", "ma nay", "ma do", "don do", "don nay", "don o dau", "no con", "con khong", "con mau", "con size", "bao nhieu", "the nao", "toi dau", "o dau", "link", "duong dan", "cho xem", "gui minh xem", "gui t xem", "gui toi xem", "gui minh", "bao lau", "bao gio", "khi nao", "ap dung sao", "dung duoc khong", "duoc khong", "them nua", "mau khac", "mau nua", "cu the hon", "chi tiet hon", "noi ro hon");
        if (!contextualFollowUp) return current;
        return history.stream()
                .filter(turn -> turn != null && "user".equals(turn.getRole()) && turn.getContent() != null)
                .filter(turn -> classify(turn.getContent()) != ChatRole.OUT_OF_SCOPE)
                .reduce((first, second) -> second)
                .map(lastUserTurn -> classify(lastUserTurn.getContent()))
                .filter(role -> role != ChatRole.OUT_OF_SCOPE)
                .orElse(current);
    }

    private boolean containsAny(String text, String... keywords) {
        for (String keyword : keywords) {
            if (text.contains(keyword)) return true;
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
