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
    KICH_THUOC_EXISTED(1006, "Mã kích thước đã tồn tại", HttpStatus.BAD_REQUEST),
    TAI_KHOAN_NOT_FOUND(1007, "Không tìm thấy tài khoản", HttpStatus.NOT_FOUND),
    TAI_KHOAN_EXISTED(1008, "Mã tài khoản đã tồn tại", HttpStatus.BAD_REQUEST),
    EMAIL_EXISTED(1009, "Email đã được sử dụng", HttpStatus.BAD_REQUEST),
    SAI_MAT_KHAU(1010, "Mật khẩu không chính xác", HttpStatus.BAD_REQUEST),
    SAN_PHAM_NOT_FOUND(1011, "Không tìm thấy sản phẩm", HttpStatus.NOT_FOUND),
    SAN_PHAM_EXISTED(1012, "Mã sản phẩm đã tồn tại", HttpStatus.BAD_REQUEST),
    CHI_TIET_SAN_PHAM_NOT_FOUND(1013, "Không tìm thấy biến thể", HttpStatus.NOT_FOUND),
    HINH_ANH_EXISTED(1014, "Mã hình ảnh đã tồn tại", HttpStatus.BAD_REQUEST),
    INVALID_PRODUCT_DATA(1015, "Dữ liệu sản phẩm không hợp lệ", HttpStatus.BAD_REQUEST),;


    private final int code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorCode(int code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }
}
