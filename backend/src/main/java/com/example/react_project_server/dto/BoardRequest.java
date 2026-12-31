package com.example.react_project_server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record BoardRequest(
        @NotBlank(message = "제목을 입력하세요.") @Size(max = 255, message = "제목은 255자까지 쓸 수 있습니다.")
        String title,
        @NotBlank(message = "내용을 입력하세요.") @Size(max = 5000, message = "내용은 5000자까지 쓸 수 있습니다.")
        String content) {
}
