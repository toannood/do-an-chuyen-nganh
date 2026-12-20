package com.quy.toranoshop.chatbot.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.quy.toranoshop.common.exception.AppException;
import org.junit.jupiter.api.Test;

class ChatbotMessageValidatorTest {

    @Test
    void trimsValidMessages() {
        assertEquals("Tư vấn áo polo", ChatbotMessageValidator.validate("  Tư vấn áo polo  "));
    }

    @Test
    void validatesRawLengthAndUsesTheSameMessageForInvalidInput() {
        String limit = "x".repeat(500);
        assertEquals(limit, ChatbotMessageValidator.validate(limit));
        for (String value : new String[]{null, "", "   ", limit + "x", limit + " "}) {
            var error = assertThrows(AppException.class, () -> ChatbotMessageValidator.validate(value));
            assertEquals("Vui lòng nhập nội dung câu hỏi hợp lệ", error.getMessage());
        }
    }
}
