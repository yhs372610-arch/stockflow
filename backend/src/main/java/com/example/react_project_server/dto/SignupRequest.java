package com.example.react_project_server.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignupRequest(
        @NotBlank(message = "아이디를 입력하세요.") @Size(max = 50, message = "아이디는 50자까지 쓸 수 있습니다.")
        String username,
        @NotNull(message = "비밀번호를 입력하세요.")
        @Pattern(regexp = "[\\x21-\\x7E]{8,64}", message = "비밀번호는 영문, 숫자, 기호로 8~64자를 입력하세요.")
        String password,
        @NotBlank(message = "이름을 입력하세요.") @Size(max = 50, message = "이름은 50자까지 쓸 수 있습니다.")
        String name) {
}
