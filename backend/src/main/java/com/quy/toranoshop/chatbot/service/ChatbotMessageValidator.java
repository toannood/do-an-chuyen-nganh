package com.quy.toranoshop.chatbot.service;

import com.quy.toranoshop.common.exception.AppException;
import com.quy.toranoshop.enums.ErrorCode;

public final class ChatbotMessageValidator {

    public static final int MAX_MESSAGE_LENGTH = 500;

    private ChatbotMessageValidator() {}

    public static String validate(String message) {
        String trimmed = message == null ? "" : message.strip();
        if (trimmed.isEmpty() || message.length() > MAX_MESSAGE_LENGTH) {
            throw new AppException(ErrorCode.INVALID_PRODUCT_DATA, "Vui lòng nhập nội dung câu hỏi hợp lệ");
        }
        return trimmed;
    }
}
