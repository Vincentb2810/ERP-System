package com.nebenprojekt.backend.lager;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductRepository productRepository;

    public ProductController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll() {
        return productRepository.findAllWithStock().stream().map(ProductResponse::from).toList();
    }
}
