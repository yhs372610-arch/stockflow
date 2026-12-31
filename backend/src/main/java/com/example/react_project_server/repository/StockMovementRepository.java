package com.example.react_project_server.repository;

import com.example.react_project_server.entity.MovementType;
import com.example.react_project_server.entity.StockMovement;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    Optional<StockMovement> findByRequestId(String requestId);

    List<StockMovement> findTop50ByProductIdOrderByIdDesc(Long productId);

    boolean existsByProductIdAndTypeNot(Long productId, MovementType type);

    void deleteByProductId(Long productId);
}
