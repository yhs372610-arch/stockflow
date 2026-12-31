package com.example.react_project_server.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** id를 받지 않으므로 등록 요청으로 기존 상품을 덮어쓸 수 없다. */
public record ProductCreateRequest(
        @NotBlank(message = "상품코드를 입력하세요.") @Size(max = 255, message = "상품코드가 너무 깁니다.")
        String sku,
        @NotBlank(message = "상품명을 입력하세요.") @Size(max = 255, message = "상품명이 너무 깁니다.")
        String name,
        @Size(max = 255, message = "카테고리가 너무 깁니다.") String category,
        @Size(max = 255, message = "보관 위치가 너무 깁니다.") String location,
        @NotNull(message = "재고 수량을 입력하세요.") @Min(value = 0, message = "재고 수량은 0 이상이어야 합니다.")
        Integer quantity,
        @NotNull(message = "안전재고를 입력하세요.") @Min(value = 0, message = "안전재고는 0 이상이어야 합니다.")
        Integer minQuantity) {
}
