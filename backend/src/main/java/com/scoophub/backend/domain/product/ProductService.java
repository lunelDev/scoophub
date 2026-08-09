package com.scoophub.backend.domain.product;

import com.scoophub.backend.domain.user.User;
import com.scoophub.backend.domain.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

import static com.scoophub.backend.domain.product.ProductDto.*;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    // ---------------------------
    // Public (승인된 제품만 노출)
    // ---------------------------
    @Transactional(readOnly = true)
    public List<ProductResponse> listApproved() {
        return toResponses(productRepository.findAllByStatusOrderByCreatedAtDesc(ProductStatus.APPROVED));
    }

    @Transactional(readOnly = true)
    public ProductResponse getApproved(Long id) {
        Product p = productRepository.findById(id)
                .filter(x -> x.getStatus() == ProductStatus.APPROVED)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));
        return toResponse(p, emailOf(p.getCreatedBy()));
    }

    // ---------------------------
    // Company (본인 소유 제품)
    // ---------------------------
    @Transactional
    public ProductResponse create(Long userId, CreateProductRequest req) {
        String name = req.name() == null ? "" : req.name().trim();
        if (name.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "NAME_REQUIRED");
        }
        int price = req.price() == null ? 0 : req.price();
        if (price < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "INVALID_PRICE");
        }

        Product p = Product.create(
                name,
                trimToEmpty(req.brand()),
                trimToNull(req.flavor()),
                price,
                userId
        );
        productRepository.save(p);
        return toResponse(p, emailOf(userId));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listMine(Long userId) {
        return toResponses(productRepository.findAllByCreatedByOrderByCreatedAtDesc(userId));
    }

    // ---------------------------
    // Admin (전체 + 승인/거절)
    // ---------------------------
    @Transactional(readOnly = true)
    public List<ProductResponse> listAll() {
        return toResponses(productRepository.findAllByOrderByCreatedAtDesc());
    }

    @Transactional
    public void approve(Long id) {
        findOr404(id).approve();
    }

    @Transactional
    public void reject(Long id, String reason) {
        findOr404(id).reject(trimToNull(reason));
    }

    // ---------------------------
    // Helpers
    // ---------------------------
    private Product findOr404(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND"));
    }

    private List<ProductResponse> toResponses(List<Product> products) {
        Map<Long, String> emails = emailMap(products);
        return products.stream()
                .map(p -> toResponse(p, emails.get(p.getCreatedBy())))
                .toList();
    }

    /** created_by 사용자들의 이메일을 한 번에 조회해 N+1을 피한다 */
    private Map<Long, String> emailMap(List<Product> products) {
        List<Long> ids = products.stream()
                .map(Product::getCreatedBy)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (ids.isEmpty()) return Map.of();
        return userRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(User::getId, User::getEmail, (a, b) -> a));
    }

    private String emailOf(Long userId) {
        if (userId == null) return null;
        return userRepository.findById(userId).map(User::getEmail).orElse(null);
    }

    private ProductResponse toResponse(Product p, String companyEmail) {
        Nutrition nutrition = new Nutrition(
                p.getCalories(),
                p.getProtein(),
                p.getCarbs(),
                p.getFat(),
                p.getSugar(),
                p.getSodium()
        );
        return new ProductResponse(
                p.getId(),
                p.getName(),
                p.getBrand(),
                p.flavor(),
                p.getPrice(),
                null, // rating: 별점 시스템 도입 전까지 null
                p.getStatus().name(),
                p.getRejectedReason(),
                companyEmail,
                nutrition,
                p.getCreatedAt()
        );
    }

    private static String trimToEmpty(String s) {
        return s == null ? "" : s.trim();
    }

    private static String trimToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }
}
