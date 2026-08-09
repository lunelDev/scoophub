package com.scoophub.backend.domain.product;

import com.scoophub.backend.global.security.AuthPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import static com.scoophub.backend.domain.product.ProductDto.*;

/** 회사 소유 제품 관리. SecurityConfig 에서 COMPANY/ADMIN 권한 필요. */
@RestController
@RequestMapping("/api/company/products")
@RequiredArgsConstructor
public class CompanyProductController {

    private final ProductService productService;

    @GetMapping
    public ProductListResponse myProducts(@AuthenticationPrincipal AuthPrincipal principal) {
        return new ProductListResponse(productService.listMine(principal.userId()));
    }

    @PostMapping
    public ProductResponse create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @RequestBody @Valid CreateProductRequest req
    ) {
        return productService.create(principal.userId(), req);
    }
}
