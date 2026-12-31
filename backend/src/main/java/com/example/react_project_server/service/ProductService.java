package com.example.react_project_server.service;

import com.example.react_project_server.dto.ProductCreateRequest;
import com.example.react_project_server.dto.ProductUpdateRequest;
import com.example.react_project_server.entity.MovementType;
import com.example.react_project_server.entity.Product;
import com.example.react_project_server.entity.StockMovement;
import com.example.react_project_server.exception.ApiException;
import com.example.react_project_server.repository.ProductRepository;
import com.example.react_project_server.repository.StockMovementRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final StockMovementRepository movementRepository;

    // 상품 등록: 첫 수량도 이력으로 남겨 이력 합계와 재고가 처음부터 맞게 한다
    @Transactional
    public Product insert(ProductCreateRequest request, Long loginId, String loginName) {
        if (productRepository.existsBySku(request.sku())) {
            throw ApiException.conflict("이미 등록된 상품코드입니다.");
        }

        Product product = new Product();
        product.setSku(request.sku());
        product.setName(request.name());
        product.setCategory(request.category());
        product.setLocation(request.location());
        product.setQuantity(request.quantity());
        product.setMinQuantity(request.minQuantity());
        productRepository.save(product);

        movementRepository.save(new StockMovement(UUID.randomUUID().toString(), product,
                MovementType.INITIAL, request.quantity(), loginId, loginName));
        return product;
    }

    // 전체 상품 조회
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // 상품 상세 조회
    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("상품을 찾을 수 없습니다."));
    }

    // 상품 수정: UPDATE가 quantity 컬럼까지 다시 쓰므로 입출고와 같은 잠금을 잡는다
    @Transactional
    public Product update(Long id, ProductUpdateRequest request) {
        Product product = findForUpdate(id);

        product.setName(request.name());
        product.setCategory(request.category());
        product.setLocation(request.location());
        product.setMinQuantity(request.minQuantity());
        return product;
    }

    // 상품 삭제: 입출고 이력이 있으면 지우지 않는다
    @Transactional
    public boolean delete(Long id) {
        Product product = findForUpdate(id);

        if (movementRepository.existsByProductIdAndTypeNot(id, MovementType.INITIAL)) {
            throw ApiException.conflict("입출고 이력이 있는 상품은 삭제할 수 없습니다.");
        }
        movementRepository.deleteByProductId(id);
        productRepository.delete(product);
        return true;
    }

    private Product findForUpdate(Long id) {
        return productRepository.findByIdForUpdate(id)
                .orElseThrow(() -> ApiException.notFound("상품을 찾을 수 없습니다."));
    }
}
