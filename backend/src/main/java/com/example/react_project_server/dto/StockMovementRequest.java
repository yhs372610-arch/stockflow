package com.example.react_project_server.dto;

import com.example.react_project_server.entity.MovementType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** requestId는 화면이 만드는 요청 고유 번호다. 같은 번호가 다시 오면 한 번만 처리한다. */
public record StockMovementRequest(
        @NotBlank(message = "요청 번호가 필요합니다.") @Size(max = 64, message = "요청 번호가 너무 깁니다.")
        String requestId,
        @NotNull(message = "입고 또는 출고를 선택하세요.")
        MovementType type,
        @NotNull(message = "수량을 입력하세요.") @Min(value = 1, message = "수량은 1 이상이어야 합니다.")
        @Max(value = 1_000_000, message = "한 번에 1,000,000개까지 처리할 수 있습니다.")
        Integer quantity) {
}
