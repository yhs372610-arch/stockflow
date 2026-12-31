package com.example.react_project_server.service;

import com.example.react_project_server.dto.StockMovementRequest;
import com.example.react_project_server.dto.StockMovementResponse;
import com.example.react_project_server.entity.MovementType;
import com.example.react_project_server.entity.Product;
import com.example.react_project_server.entity.StockMovement;
import com.example.react_project_server.exception.ApiException;
import com.example.react_project_server.repository.ProductRepository;
import com.example.react_project_server.repository.StockMovementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StockService {
    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    // 입고·출고: 수량 변경과 이력 저장을 한 트랜잭션으로 묶는다
    @Transactional
    public StockMovementResponse move(Long productId, StockMovementRequest request, Long loginId, String loginName) {
        if (request.type() == MovementType.INITIAL) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "입고 또는 출고만 요청할 수 있습니다.");
        }

        // 잠금을 먼저 잡아야 뒤따라온 같은 요청이 앞 요청의 이력을 볼 수 있다
        Product product = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> ApiException.notFound("상품을 찾을 수 없습니다."));

        StockMovement processed = movementRepository.findByRequestId(request.requestId()).orElse(null);
        if (processed != null) {
            boolean sameRequest = processed.getProduct().getId().equals(productId)
                    && processed.getType() == request.type()
                    && processed.getQuantity() == request.quantity();
            if (!sameRequest) {
                throw ApiException.conflict("이미 다른 내용으로 처리된 요청 번호입니다.");
            }
            return StockMovementResponse.from(processed);
        }

        long balance = request.type() == MovementType.IN
                ? (long) product.getQuantity() + request.quantity()
                : (long) product.getQuantity() - request.quantity();
        if (balance < 0) {
            throw ApiException.conflict("재고가 부족합니다. 현재 재고는 " + product.getQuantity() + "개입니다.");
        }
        if (balance > Integer.MAX_VALUE) {
            throw ApiException.conflict("보관할 수 있는 최대 수량을 넘었습니다.");
        }

        product.setQuantity((int) balance);
        return StockMovementResponse.from(movementRepository.save(new StockMovement(
                request.requestId(), product, request.type(), request.quantity(), loginId, loginName)));
    }

    // 최근 이력 50건
    @Transactional(readOnly = true)
    public List<StockMovementResponse> findRecent(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw ApiException.notFound("상품을 찾을 수 없습니다.");
        }
        return movementRepository.findTop50ByProductIdOrderByIdDesc(productId).stream()
                .map(StockMovementResponse::from).toList();
    }
}
