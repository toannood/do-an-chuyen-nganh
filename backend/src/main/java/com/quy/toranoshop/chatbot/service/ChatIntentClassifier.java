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

        if (containsAny(normalized, "phoi do", "phoi voi", "mac voi", "ket hop", "outfit", "bo do", "phong cach", "di lam", "cong so", "di choi", "dao pho", "hen ho", "cuoi tuan", "di tiec", "di dam cuoi", "di du lich", "goi y mac", "mac gi")) {
            return ChatRole.STYLING;
        }
        if (containsAny(normalized, "khuyen mai", "voucher", "ma giam", "uu dai", "giam gia", "sale")) {
            return ChatRole.PROMOTION;
        }
        if (containsAny(normalized, "don hang", "dat hang", "theo doi", "giao hang", "van chuyen", "thanh toan", "doi tra", "hoan tien", "ship")) {
            return ChatRole.ORDER;
        }
        if (containsAny(normalized, "san pham", "ao ", "quan ", "size", "kich thuoc", "mau", "gia", "ton kho", "con hang", "chat lieu", "tu van")) {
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
        boolean contextualFollowUp = containsAny(normalized, "re nhat", "gia thap nhat", "gia mem nhat", "cai nao", "mau nao", "size nao", "cai nay", "mau nay", "mau do", "no con", "con khong", "bao nhieu", "the nao");
        if (!contextualFollowUp) return current;
        return history.stream()
                .filter(turn -> turn != null && "user".equals(turn.getRole()) && turn.getContent() != null)
                .reduce((first, second) -> second)
                .map(lastUserTurn -> classify(lastUserTurn.getContent()))
                .filter(role -> role == ChatRole.PRODUCT || role == ChatRole.STYLING)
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
