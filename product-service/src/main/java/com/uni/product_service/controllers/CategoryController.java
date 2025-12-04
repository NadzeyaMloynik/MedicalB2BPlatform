package com.uni.product_service.controllers;

import com.uni.product_service.dtos.create.CreateCategoryDto;
import com.uni.product_service.dtos.out.CategoryDto;
import com.uni.product_service.dtos.update.UpdateCategoryDto;
import com.uni.product_service.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(@RequestBody @Valid CreateCategoryDto createCategoryDto) {
        return ResponseEntity.ok(categoryService.createCategory(createCategoryDto));
    }

    @GetMapping
    public ResponseEntity<Page<CategoryDto>> getCategories(@RequestParam(required = false) final List<Long> ids,
                                                           @RequestParam(required = false) final String name,
                                                           @RequestParam(required = false) final Boolean availability,
                                                           @RequestParam(defaultValue = "0") final int page,
                                                           @RequestParam(defaultValue = "10") final int size) {
        return ResponseEntity.ok(categoryService.getCategories(ids, name, availability, page, size));
    }

    @PutMapping("/{id}")
    public ResponseEntity<CategoryDto> updateCategory(@PathVariable Long id, @RequestBody @Valid UpdateCategoryDto updateCategoryDto) {
        return ResponseEntity.ok(categoryService.updateCategory(id, updateCategoryDto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CategoryDto> getCategory(@PathVariable Long id) {
        return ResponseEntity.ok(categoryService.getCategory(id));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<Void> changeCategoryStatus(@PathVariable Long id, @RequestParam boolean status) {
        categoryService.changeCategoryStatus(id, status);
        return ResponseEntity.ok().build();
    }

}
