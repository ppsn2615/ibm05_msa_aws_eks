package com.example.msa.ordering.service;

import com.example.msa.ordering.domain.Ordering;
import com.example.msa.ordering.dto.ProductDTO;
import com.example.msa.ordering.dto.OrderCreateDTO;
import com.example.msa.ordering.dto.ProductUpdateStockDTO;
import com.example.msa.ordering.repository.OrderingRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.http.*;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

@Service
@Transactional
public class OrderingService {
    private final OrderingRepository orderingRepository;
    private final RestTemplate restTemplate;
    private final ProductFeign productFeign;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public OrderingService(OrderingRepository orderingRepository, RestTemplate restTemplate, ProductFeign productFeign, KafkaTemplate<String, Object> kafkaTemplate) {
        this.orderingRepository = orderingRepository;
        this.restTemplate = restTemplate;
        this.productFeign = productFeign;
        this.kafkaTemplate = kafkaTemplate;
    }

    // 방식2. openFeign (동기 처리)
    // 방식3. kafka (비동기 처리)
    // 2) circuitBreaker가 발동되어서 아래 메서드 요청이 들어오면 바로 product-service에 대한 요청을 차단해야 하고
    @CircuitBreaker(name = "productService", fallbackMethod = "fallbackProductService")
    public Ordering orderFeignKafkaCreate(OrderCreateDTO orderDTO, String userId) {
        // 1. 제품조회 => 1) 지연이 일어날 예정
        ProductDTO productDTO = productFeign.getProductById(orderDTO.getProductId(), userId);
        int quantity = orderDTO.getProductCount();
        assert productDTO != null;
        if (productDTO.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("제고 부족");
        } else {
            ProductUpdateStockDTO productUpdateStockDTO = ProductUpdateStockDTO
                    .builder()
                    .productId(orderDTO.getProductId())
                    .stockQuantity(orderDTO.getProductCount())
                    .build();
//            productFeign.updateProductStock(productUpdateStockDTO);
            kafkaTemplate.send("update-stock-topic", productUpdateStockDTO);
        }
        Ordering ordering = Ordering.builder()
                .memberId(Long.parseLong(userId))
                .productId(orderDTO.getProductId())
                .quantity(quantity)
                .build();
        orderingRepository.save(ordering);
        return ordering;
    }

    // 방식1. RestTemplate (8장)
    public Ordering orderCreate(OrderCreateDTO orderDTO, String userId) {
        String productGetUrl = "http://product-service/product/" + orderDTO.getProductId();
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.set("X-User-Id", userId);
        HttpEntity<String> httpEntity = new HttpEntity<>(httpHeaders);
        ResponseEntity<ProductDTO> response
                = restTemplate.exchange(productGetUrl, HttpMethod.GET, httpEntity, ProductDTO.class);
        ProductDTO productDTO = response.getBody();
        int quantity = orderDTO.getProductCount();
        assert productDTO != null;
        if (productDTO.getStockQuantity() < quantity) {
            throw new IllegalArgumentException("제고 부족");
        } else {
            // 3) product put (제품 재고 업데이트) 요청 - url 패턴으로 요청
            String productPutUrl = "http://product-service/product/updatestock";
            httpHeaders.setContentType(MediaType.APPLICATION_JSON);
            HttpEntity<ProductUpdateStockDTO> updateEntity = new HttpEntity<>(
                    ProductUpdateStockDTO
                            .builder()
                            .productId(orderDTO.getProductId())
                            .stockQuantity(orderDTO.getProductCount())
                            .build()
                    , httpHeaders
            );
            // productPutUrl 로 put 요청시 updateEntity가 body에 세팅되어 나감
            restTemplate.exchange(productPutUrl, HttpMethod.PUT, updateEntity, Void.class);
        }
        Ordering ordering = Ordering.builder()
                .memberId(Long.parseLong(userId))
                .productId(orderDTO.getProductId())
                .quantity(quantity)
                .build();
        orderingRepository.save(ordering);
        return ordering;
    }
    // 3) 사용자에게 예외응답을 주어야 함, 이때 fallbackProductService를 호출
    public Ordering fallbackProductService(OrderCreateDTO orderDTO, String userId, Throwable throwable) {
        throw new RuntimeException("상품 서비스가 응답이 없어, 에러가 발생했습니다. 나중에 다시 해주세요.");
    }
}
