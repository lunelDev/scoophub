package com.scoophub.backend.domain.product;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import static com.scoophub.backend.domain.product.ProductDto.*;

/** 관리자 제품 검수. SecurityConfig 에서 ADMIN 권한 필요. */
@RestController
@RequestMapping("/api/admin/products")
@RequiredArgsConstructor
public class AdminProductController {

    private final ProductService productService;

    @GetMapping
    public ProductListResponse list() {
        return new ProductListResponse(productService.listAll());
    }

    @PatchMapping("/{id}/approve")
    public void approve(@PathVariable Long id) {
        productService.approve(id);
    }

    @PatchMapping("/{id}/reject")
    public void reject(
            @PathVariable Long id,
            @RequestBody(required = false) RejectRequest body
    ) {
        productService.reject(id, body == null ? null : body.reason());
    }
}
