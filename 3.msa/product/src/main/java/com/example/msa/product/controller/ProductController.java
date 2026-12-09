package com.example.msa.product.controller;

import com.example.msa.product.domain.Product;
import com.example.msa.product.dto.ProductRegisterDTO;
import com.example.msa.product.dto.ProductResDTO;
import com.example.msa.product.dto.ProductUpdateStockDTO;
import com.example.msa.product.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    // 상품 등록 API
    @PostMapping("/create")
    public ResponseEntity<?> productCreate(
            @RequestBody ProductRegisterDTO dto,
            @RequestHeader("X-User-Id") String userId
    ) {
        Product product = productService.productCreate(dto, userId);
        return new ResponseEntity<>(product.getId(), HttpStatus.CREATED);
    }

    // 재고 조회 API
    @GetMapping("{id}")
    public ResponseEntity<?> productDetail(@PathVariable Long id) throws InterruptedException {
        Thread.sleep(3000L);
        ProductResDTO productResDTO = productService.productDetail(id);
        return new ResponseEntity<>(productResDTO, HttpStatus.OK);
    }

    @PutMapping("/updatestock")
    public ResponseEntity<?> productStock(@RequestBody ProductUpdateStockDTO dto) {
        Product product = productService.updateStockQuantity(dto);
        return new ResponseEntity<>(product.getId(), HttpStatus.OK);
    }
}
