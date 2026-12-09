package com.example.msa.product.service;

import com.example.msa.product.domain.Product;
import com.example.msa.product.dto.ProductRegisterDTO;
import com.example.msa.product.dto.ProductResDTO;
import com.example.msa.product.dto.ProductUpdateStockDTO;
import com.example.msa.product.repository.ProductRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    // 제품등록
    public Product productCreate(ProductRegisterDTO dto, String userId) {
        Product product = productRepository.save(dto.toEntity(Long.parseLong(userId)));
        return product;
    }

    // 재고 조회
    public ProductResDTO productDetail(Long id) {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new EntityNotFoundException("Product not found with id " + id));
        return ProductResDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .stockQuantity(product.getStockQuantity())
                .build();
    }

    // 재고 수량 업데이트
    public Product updateStockQuantity(ProductUpdateStockDTO dto) {
        System.out.println("update stock quantity");
        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new EntityNotFoundException("없는 상품입니다."));
        product.updateStockQuantity(dto.getStockQuantity());
        return product;
    }

    @KafkaListener(topics = "update-stock-topic", containerFactory = "kafkaListener")
    public Product stockConsumer(String message) {
        System.out.println("consumer message: " + message);
        ObjectMapper objectMapper = new ObjectMapper();
        ProductUpdateStockDTO dto;
        try {
            dto = objectMapper.readValue(message, ProductUpdateStockDTO.class);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
        return this.updateStockQuantity(dto);
    }
}
