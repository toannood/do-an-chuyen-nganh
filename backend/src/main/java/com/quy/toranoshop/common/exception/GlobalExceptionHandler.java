package com.quy.toranoshop.common.exception;

import com.quy.toranoshop.common.dto.ApiResponse;
import com.quy.toranoshop.enums.ErrorCode;
import org.hibernate.exception.JDBCConnectionException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Void>> handleAppException(AppException ex) {
        ErrorCode errorCode = ex.getErrorCode();
        ApiResponse<Void> response = ApiResponse.error(errorCode.getCode(), ex.getMessage());
        return ResponseEntity.status(errorCode.getHttpStatus()).body(response);
    }

    @ExceptionHandler({
            CannotCreateTransactionException.class,
            TransactionException.class,
            DataAccessException.class,
            JDBCConnectionException.class
    })
    public ResponseEntity<ApiResponse<Void>> handleDatabaseConnectionException(Exception ex) {
        ApiResponse<Void> response = ApiResponse.error(
                HttpStatus.SERVICE_UNAVAILABLE.value(),
                "Không thể kết nối với cơ sở dữ liệu"
        );
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleGeneralException(Exception ex) {
        ex.printStackTrace();
        ApiResponse<Void> response = ApiResponse.error(
                ErrorCode.UNCATEGORIZED_EXCEPTION.getCode(),
                ex.getClass().getSimpleName() + ": " + ex.getMessage()
        );
        return ResponseEntity.status(ErrorCode.UNCATEGORIZED_EXCEPTION.getHttpStatus()).body(response);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidationException(
            MethodArgumentNotValidException ex
    ) {
        String message = ex.getBindingResult().getFieldError() != null
                ? ex.getBindingResult().getFieldError().getDefaultMessage()
                : ErrorCode.INVALID_PRODUCT_DATA.getMessage();
        ApiResponse<Void> response = ApiResponse.error(ErrorCode.INVALID_PRODUCT_DATA.getCode(), message);
        return ResponseEntity.status(ErrorCode.INVALID_PRODUCT_DATA.getHttpStatus()).body(response);
    }
}
