package com.example.msa.product.domain;

import com.example.msa.common.domain.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Getter
public class Product extends BaseTimeEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private Integer price;
    private Integer stockQuantity;
    @Column(nullable = false)
    private Long memberId;

    // 재고감소 .. 서비스에서 호출
    public void updateStockQuantity(Integer stockQuantity) {
        this.stockQuantity = this.stockQuantity - stockQuantity;
    }
}
