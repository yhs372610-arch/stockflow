package com.example.react_project_server.controller;

import com.example.react_project_server.dto.ProductCreateRequest;
import com.example.react_project_server.dto.ProductUpdateRequest;
import com.example.react_project_server.dto.StockMovementRequest;
import com.example.react_project_server.dto.StockMovementResponse;
import com.example.react_project_server.entity.Product;
import com.example.react_project_server.service.ProductService;
import com.example.react_project_server.service.StockService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final StockService stockService;

    // 상품 등록
    @PostMapping("/insert")
    public Product insert(@Valid @RequestBody ProductCreateRequest request,
                          @SessionAttribute Long loginId, @SessionAttribute String loginName) {
        return productService.insert(request, loginId, loginName);
    }

    // 전체 상품 조회
    @GetMapping("/list")
    public List<Product> findAll() {
        return productService.findAll();
    }

    // 상품 상세 조회
    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id) {
        return productService.findById(id);
    }

    // 상품 수정
    @PutMapping("/update/{id}")
    public Product update(@PathVariable Long id,
                          @Valid @RequestBody ProductUpdateRequest request) {

        return productService.update(id, request);
    }

    // 상품 삭제
    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return productService.delete(id);
    }

    // 입고·출고
    @PostMapping("/{id}/movements")
    public StockMovementResponse move(@PathVariable Long id, @Valid @RequestBody StockMovementRequest request,
                                      @SessionAttribute Long loginId, @SessionAttribute String loginName) {
        return stockService.move(id, request, loginId, loginName);
    }

    // 최근 입출고 이력
    @GetMapping("/{id}/movements")
    public List<StockMovementResponse> movements(@PathVariable Long id) {
        return stockService.findRecent(id);
    }
}
