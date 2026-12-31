package com.example.react_project_server.service;

import com.example.react_project_server.entity.Product;
import com.example.react_project_server.repository.ProductRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    // 상품 등록
    public Product insert(Product product) {
        return productRepository.save(product);
    }

    // 전체 상품 조회
    public List<Product> findAll() {
        return productRepository.findAll();
    }

    // 상품 상세 조회
    public Product findById(Long id) {
        return productRepository.findById(id).orElse(null);
    }

    // 상품 수정
    public Product update(Long id, Product product) {

        Product oldProduct =
                productRepository.findById(id).orElse(null);

        if (oldProduct == null) {
            return null;
        }

        oldProduct.setName(product.getName());
        oldProduct.setCategory(product.getCategory());
        oldProduct.setLocation(product.getLocation());
        oldProduct.setMinQuantity(product.getMinQuantity());

        return productRepository.save(oldProduct);
    }

    // 상품 삭제
    public boolean delete(Long id) {

        if (productRepository.existsById(id)) {

            productRepository.deleteById(id);
            return true;

        }

        return false;
    }
}
