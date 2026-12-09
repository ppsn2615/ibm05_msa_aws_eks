package com.example.msa.ordering.service;

import com.example.msa.ordering.dto.ProductDTO;
import com.example.msa.ordering.dto.ProductUpdateStockDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "product-service")
public interface ProductFeign {
    @GetMapping("/product/{productId}")
    ProductDTO getProductById(@PathVariable Long productId, @RequestHeader("X-User-Id") String userId);

    @PutMapping("/product/updatestock")
    void updateProductStock(@RequestBody ProductUpdateStockDTO dto);
}
