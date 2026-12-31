package com.example.react_project_server.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/** 재고가 바뀔 때마다 한 줄씩 쌓이는 이력. 저장한 뒤에는 수정하지 않는다. */
@Entity
@Table(name = "stock_movements")
@Getter
@NoArgsConstructor
public class StockMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 같은 요청이 두 번 저장되지 않도록 DB에서도 막는다
    @Column(nullable = false, unique = true, length = 64)
    private String requestId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, columnDefinition = "varchar(10)")
    private MovementType type;
    private int quantity;
    // 이 이력을 반영한 뒤의 재고
    private int balanceAfter;
    @Column(nullable = false)
    private Long memberId;
    @Column(nullable = false)
    private String memberName;
    @Column(nullable = false)
    private LocalDateTime createdAt;

    public StockMovement(String requestId, Product product, MovementType type, int quantity,
                         Long memberId, String memberName) {
        this.requestId = requestId;
        this.product = product;
        this.type = type;
        this.quantity = quantity;
        this.balanceAfter = product.getQuantity();
        this.memberId = memberId;
        this.memberName = memberName;
        this.createdAt = LocalDateTime.now();
    }
}
