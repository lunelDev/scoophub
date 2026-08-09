package com.scoophub.backend.domain.product;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

import static lombok.AccessLevel.PROTECTED;

@Getter
@NoArgsConstructor(access = PROTECTED)
@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 255)
    private String name;

    @Column(nullable = false, length = 255)
    private String brand;

    @Column(name = "flavor_category", length = 100)
    private String flavorCategory;

    @Column(name = "flavor_text", length = 255)
    private String flavorText;

    @Column(nullable = false)
    private int price;

    @Column(nullable = false)
    private int calories;

    @Column(nullable = false)
    private int protein;

    @Column(nullable = false)
    private int carbs;

    @Column(nullable = false)
    private int fat;

    @Column(nullable = false)
    private int sugar;

    @Column(nullable = false)
    private int sodium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ProductStatus status;

    @Column(name = "rejected_reason", length = 500)
    private String rejectedReason;

    @Column(name = "created_by")
    private Long createdBy;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    public static Product create(String name, String brand, String flavor, int price, Long createdBy) {
        Product p = new Product();
        p.name = name;
        p.brand = brand;
        p.flavorText = flavor;
        p.price = price;
        p.createdBy = createdBy;
        p.status = ProductStatus.PENDING;
        return p;
    }

    public void approve() {
        this.status = ProductStatus.APPROVED;
        this.rejectedReason = null;
    }

    public void reject(String reason) {
        this.status = ProductStatus.REJECTED;
        this.rejectedReason = reason;
    }

    /** 프론트가 사용하는 단일 flavor 값 (flavor_text 우선, 없으면 flavor_category) */
    public String flavor() {
        if (flavorText != null && !flavorText.isBlank()) return flavorText;
        return flavorCategory;
    }

    @PrePersist
    void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        if (createdAt == null) createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = OffsetDateTime.now();
    }
}
