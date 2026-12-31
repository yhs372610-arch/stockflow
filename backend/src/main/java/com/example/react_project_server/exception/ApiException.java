package com.example.react_project_server.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/** 클라이언트에게 상태 코드와 안내 문구를 돌려줄 때 던지는 예외. */
@Getter
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
