package com.scoophub.backend.global.error;

import org.springframework.http.HttpStatus;

import java.time.OffsetDateTime;

/**
 * 모든 API 에러의 공통 응답 형태.
 * 프론트(api.js)는 이 중 message 필드를 사용자에게 노출한다.
 */
public record ErrorResponse(
        int status,
        String error,
        String message,
        OffsetDateTime timestamp
) {
    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(
                status.value(),
                status.getReasonPhrase(),
                message,
                OffsetDateTime.now()
        );
    }
}
