package com.uni.product_service.controllers;

import com.uni.product_service.dtos.create.CreateProductDto;
import com.uni.product_service.dtos.out.ProductDto;
import com.uni.product_service.dtos.update.UpdateProductDto;
import com.uni.product_service.services.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    @GetMapping
    public ResponseEntity<Page<ProductDto>> getProducts(@RequestParam(required = false) final List<Long> ids,
                                                        @RequestParam(required = false) final Long companyId,
                                                        @RequestParam(required = false) final Long categoryId,
                                                        @RequestParam(required = false) final String name,
                                                        @RequestParam(required = false) final Boolean availability,
                                                        @RequestParam(required = false) final BigDecimal minPrice,
                                                        @RequestParam(required = false) final BigDecimal maxPrice,
                                                        @RequestParam(defaultValue = "0") final int page,
                                                        @RequestParam(defaultValue = "10") final int size) {
        return ResponseEntity.ok(productService.getProducts(ids, companyId, categoryId, name, availability, minPrice, maxPrice, page, size));
    }

    @PostMapping
    public ResponseEntity<ProductDto> createProduct(@RequestBody @Valid final CreateProductDto productDto) {
        return ResponseEntity.ok(productService.createProduct(productDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProduct(@PathVariable final Long id) {
        return ResponseEntity.ok(productService.getProduct(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable final Long id,
                                                    @RequestBody @Valid final UpdateProductDto productDto) {
        return ResponseEntity.ok(productService.updateProduct(id, productDto));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> changeProductStatus(@PathVariable final Long id, @RequestParam final boolean status) {
        productService.changeProductStatus(id, status);
        return ResponseEntity.ok().build();
    }

}
