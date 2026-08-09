package com.scoophub.backend.domain.product;

import jakarta.validation.constraints.NotBlank;

import java.time.OffsetDateTime;
import java.util.List;

public class ProductDto {

    /** 회사의 제품 등록 요청 (프론트: POST /api/company/products) */
    public record CreateProductRequest(
            @NotBlank String name,
            String brand,
            String flavor,
            Integer price
    ) {}

    /** 관리자의 제품 거절 요청 (선택적 사유) */
    public record RejectRequest(
            String reason
    ) {}

    /** 프론트 ProductCard / ProductDetail 이 기대하는 영양 정보 형태 */
    public record Nutrition(
            Integer calories,
            Integer proteinG,
            Integer carbsG,
            Integer fatG,
            Integer sugarG,
            Integer sodiumMg
    ) {}

    public record ProductResponse(
            Long id,
            String name,
            String brand,
            String flavor,
            Integer price,
            Double rating,
            String status,
            String rejectedReason,
            String companyEmail,
            Nutrition nutrition,
            OffsetDateTime createdAt
    ) {}

    /** 프론트는 항상 { products: [...] } 형태를 기대 */
    public record ProductListResponse(
            List<ProductResponse> products
    ) {}
}
