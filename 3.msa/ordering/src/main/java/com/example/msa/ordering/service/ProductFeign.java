package com.example.msa.ordering.service;

import com.example.msa.ordering.dto.ProductDTO;
import com.example.msa.ordering.dto.ProductUpdateStockDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

// name은 eureka에 등록된 호출할 서비스의 이름
// url은 k8s에서 service명
@FeignClient(name = "product-service", url="http://product-service")
public interface ProductFeign {
    @GetMapping("/product/{productId}")
    ProductDTO getProductById(@PathVariable Long productId, @RequestHeader("X-User-Id") String userId);

    @PutMapping("/product/updatestock")
    void updateProductStock(@RequestBody ProductUpdateStockDTO dto);
}
