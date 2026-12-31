package com.example.react_project_server.dto;

import com.example.react_project_server.entity.MovementType;
import com.example.react_project_server.entity.StockMovement;

import java.time.LocalDateTime;

public record StockMovementResponse(Long id, MovementType type, int quantity, int balanceAfter,
                                    String memberName, LocalDateTime createdAt) {

    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(movement.getId(), movement.getType(), movement.getQuantity(),
                movement.getBalanceAfter(), movement.getMemberName(), movement.getCreatedAt());
    }
}
