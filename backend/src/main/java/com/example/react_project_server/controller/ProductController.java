package com.example.react_project_server.controller;

import com.example.react_project_server.entity.Product;
import com.example.react_project_server.service.ProductService;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    // 상품 등록
    @PostMapping("/insert")
    public Product insert(@RequestBody Product product) {
        return productService.insert(product);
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
                          @RequestBody Product product) {

        return productService.update(id, product);
    }

    // 상품 삭제
    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return productService.delete(id);
    }
}
