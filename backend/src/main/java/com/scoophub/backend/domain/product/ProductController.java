package com.scoophub.backend.domain.product;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.scoophub.backend.domain.product.ProductDto.*;

/** 공개 제품 조회 (승인된 제품만). SecurityConfig 에서 GET 은 permitAll. */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ProductListResponse list() {
        return new ProductListResponse(productService.listApproved());
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return productService.getApproved(id);
    }
}
