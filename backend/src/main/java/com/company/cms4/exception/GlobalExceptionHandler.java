package com.company.cms4.exception;

import com.company.cms4.dto.CommonResponses.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;

@RestControllerAdvice(basePackages = "com.company.cms4")
@Order(Ordered.HIGHEST_PRECEDENCE)
public class GlobalExceptionHandler {
    @ExceptionHandler(Cms4Exception.class)
    ResponseEntity<ErrorResponse> handleCms4(Cms4Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(ex.errorCode().status)
            .body(new ErrorResponse(ex.errorCode().name(), ex.getMessage(), List.of(), traceId(request)));
    }

    @ExceptionHandler({MaxUploadSizeExceededException.class, MultipartException.class})
    ResponseEntity<ErrorResponse> handleMultipart(Exception ex, HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
            .body(new ErrorResponse(ErrorCode.PAYLOAD_TOO_LARGE.name(), "Single files are limited to 10MB and each request is limited to 20MB.", List.of(), traceId(request)));
    }

    private String traceId(HttpServletRequest request) {
        String header = request.getHeader("X-Request-Id");
        return header == null || header.isBlank() ? UUID.randomUUID().toString() : header;
    }

    public enum ErrorCode {
        INVALID_REQUEST(HttpStatus.BAD_REQUEST),
        UNAUTHORIZED(HttpStatus.UNAUTHORIZED),
        FORBIDDEN(HttpStatus.FORBIDDEN),
        NOT_FOUND(HttpStatus.NOT_FOUND),
        CONFLICT(HttpStatus.CONFLICT),
        PAYLOAD_TOO_LARGE(HttpStatus.PAYLOAD_TOO_LARGE),
        UNSUPPORTED_MEDIA_TYPE(HttpStatus.UNSUPPORTED_MEDIA_TYPE),
        UNPROCESSABLE_ENTITY(HttpStatus.UNPROCESSABLE_ENTITY);

        private final HttpStatus status;

        ErrorCode(HttpStatus status) {
            this.status = status;
        }
    }

    public static class Cms4Exception extends RuntimeException {
        private final ErrorCode errorCode;

        public Cms4Exception(ErrorCode errorCode, String message) {
            super(message);
            this.errorCode = errorCode;
        }

        public ErrorCode errorCode() {
            return errorCode;
        }

        public static Cms4Exception badRequest(String message) {
            return new Cms4Exception(ErrorCode.INVALID_REQUEST, message);
        }

        public static Cms4Exception forbidden(String message) {
            return new Cms4Exception(ErrorCode.FORBIDDEN, message);
        }

        public static Cms4Exception notFound(String message) {
            return new Cms4Exception(ErrorCode.NOT_FOUND, message);
        }

        public static Cms4Exception conflict(String message) {
            return new Cms4Exception(ErrorCode.CONFLICT, message);
        }

        public static Cms4Exception payloadTooLarge(String message) {
            return new Cms4Exception(ErrorCode.PAYLOAD_TOO_LARGE, message);
        }

        public static Cms4Exception unsupportedMediaType(String message) {
            return new Cms4Exception(ErrorCode.UNSUPPORTED_MEDIA_TYPE, message);
        }

        public static Cms4Exception unprocessable(String message) {
            return new Cms4Exception(ErrorCode.UNPROCESSABLE_ENTITY, message);
        }
    }
}
