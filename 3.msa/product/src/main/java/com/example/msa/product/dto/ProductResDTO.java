package com.example.msa.product.dto;

import lombok.*;

// 상품 조회 요청이 들어왔을때 응답
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ProductResDTO {
    private Long id;
    private String name;
    private int price;
    private int stockQuantity;
}
