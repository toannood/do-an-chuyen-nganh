package com.quy.toranoshop.enums;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    UNCATEGORIZED_EXCEPTION(9999, "Lỗi hệ thống không xác định", HttpStatus.INTERNAL_SERVER_ERROR),
    DANH_MUC_NOT_FOUND(1001, "Không tìm thấy danh mục", HttpStatus.NOT_FOUND),
    DANH_MUC_EXISTED(1002, "Mã danh mục đã tồn tại", HttpStatus.BAD_REQUEST),
    MAU_NOT_FOUND(1003, "Không tìm thấy màu sắc", HttpStatus.NOT_FOUND),
    MAU_EXISTED(1004, "Mã màu sắc đã tồn tại", HttpStatus.BAD_REQUEST),
    KICH_THUOC_NOT_FOUND(1005, "Không tìm thấy kích thước", HttpStatus.NOT_FOUND),
    KICH_THUOC_EXISTED(1006, "Mã kích thước đã tồn tại", HttpStatus.BAD_REQUEST);

    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
