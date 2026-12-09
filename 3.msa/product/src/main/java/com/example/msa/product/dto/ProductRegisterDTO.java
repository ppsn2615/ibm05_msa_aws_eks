package com.example.msa.product.dto;

import com.example.msa.product.domain.Product;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
public class ProductRegisterDTO {
    // 제품명
    private String name;
    // 제품 카테고리
    private String category;
    // 제품 가격
    private int price;
    // 제품 재고
    private int stockQuantity;

    public Product toEntity(Long userId) {
        return Product.builder()
                .name(this.name)
                .price(this.price)
                .stockQuantity(this.stockQuantity)
                .memberId(userId)
                .build();
    }
}
