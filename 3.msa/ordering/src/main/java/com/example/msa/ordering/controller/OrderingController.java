package com.example.msa.ordering.controller;

import com.example.msa.ordering.domain.Ordering;
import com.example.msa.ordering.dto.OrderCreateDTO;
import com.example.msa.ordering.service.OrderingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ordering")
public class OrderingController {
    private final OrderingService orderingService;

    public OrderingController(OrderingService orderingService) {
        this.orderingService = orderingService;
    }

    // 매개변수 추가 => @RequestHeader("X-User-Id") String userId => ApiGateway 에서 헤더로 넘긴 X-User-Id
    @PostMapping("/create")
    public ResponseEntity<?> createOrder(
            @RequestBody OrderCreateDTO dto,
            @RequestHeader("X-User-Id") String userId) {
        Ordering ordering = orderingService.orderFeignKafkaCreate(dto, userId);
        return new ResponseEntity<>(ordering.getId(), HttpStatus.CREATED);
    }
}
