package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.quy.toranoshop.chatbot.dto.ChatbotRequest.ChatTurn;
import com.quy.toranoshop.chatbot.model.ChatRole;
import java.util.List;
import org.junit.jupiter.api.Test;

class ChatIntentClassifierTest {

    private final ChatIntentClassifier classifier = new ChatIntentClassifier();

    @Test
    void routesOutfitQuestionsToStylingRole() {
        assertEquals(ChatRole.STYLING, classifier.classify("phối đồ đi tiệc với áo polo"));
    }

    @Test
    void routesOccasionBasedClothingQuestionsToStylingRole() {
        assertEquals(ChatRole.STYLING, classifier.classify("đi làm mặc gì cho lịch sự"));
        assertEquals(ChatRole.STYLING, classifier.classify("tìm cho t 1 bộ đồ đi chơi đi"));
    }

    @Test
    void routesDiscountQuestionsToPromotionRole() {
        assertEquals(ChatRole.PROMOTION, classifier.classify("shop có mã giảm giá nào không"));
    }

    @Test
    void routesOrderTrackingQuestionsToOrderRole() {
        assertEquals(ChatRole.ORDER, classifier.classify("tra cứu trạng thái đơn hàng của tôi"));
    }

    @Test
    void routesCatalogQuestionsToProductRole() {
        assertEquals(ChatRole.PRODUCT, classifier.classify("áo này còn size L và giá bao nhiêu"));
    }

    @Test
    void routesCheapestProductFollowUpsToProductRole() {
        assertEquals(ChatRole.PRODUCT, classifier.classify("1 cái rẻ nhất"));
    }

    @Test
    void marksUnrelatedQuestionsOutOfScope() {
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("thời tiết ngày mai thế nào"));
    }

    @Test
    void distinguishesOccasionFromActualShoppingQuestion() {
        assertEquals(ChatRole.PRODUCT, classifier.classify("Áo đi làm giá bao nhiêu?"));
        assertEquals(ChatRole.PRODUCT, classifier.classify("Áo này có giảm giá không?"));
        assertEquals(ChatRole.STYLING, classifier.classify("Phối đồ đi chơi giá dưới 500k"));
        assertEquals(ChatRole.PROMOTION, classifier.classify("Áo này có dùng voucher được không?"));
        assertEquals(ChatRole.ORDER, classifier.classify("Áo công sở có đổi size được không?"));
    }

    @Test
    void matchesWholeWordsAndRecognizesCompactCodes() {
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("Xin chào shop"));
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("Bây giờ là bao nhiêu giờ?"));
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("Tạm biệt"));
        assertEquals(ChatRole.PRODUCT, classifier.classify("Tầm 300k"));
        assertEquals(ChatRole.PRODUCT, classifier.classify("HSTP904"));
        assertEquals(ChatRole.PRODUCT, classifier.classify("1m72 68kg"));
        assertEquals(ChatRole.ORDER, classifier.classify("DH00013"));
        assertEquals(ChatRole.ORDER, classifier.classify("OW1-000019"));
        assertEquals(ChatRole.ORDER, classifier.classify("Tra cứu đơn 35"));
    }

    @Test
    void keepsStylingPreferencesInContextAndAllowsTopicChanges() {
        ChatTurn turn = new ChatTurn();
        turn.setRole("user");
        turn.setContent("Phối đồ đi làm");
        List<ChatTurn> history = List.of(turn);
        assertEquals(ChatRole.STYLING, classifier.classify("Áo polo màu đen", history));
        assertEquals(ChatRole.STYLING, classifier.classify("Trẻ trung năng động", history));
        assertEquals(ChatRole.PRODUCT, classifier.classify("Áo polo màu đen còn size L không?", history));
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("Gửi mình hotline CSKH", history));
        assertEquals(ChatRole.OUT_OF_SCOPE, classifier.classify("Doanh thu áo polo", history));
    }
}
