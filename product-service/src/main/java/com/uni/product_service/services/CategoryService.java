package com.uni.product_service.services;

import com.uni.product_service.dtos.create.CreateCategoryDto;
import com.uni.product_service.dtos.out.CategoryDto;
import com.uni.product_service.dtos.update.UpdateCategoryDto;
import com.uni.product_service.exceptions.categories.CategoryNameAlreadyInUseException;
import com.uni.product_service.exceptions.categories.NoSuchCategoryException;
import com.uni.product_service.mappers.CategoryMapper;
import com.uni.product_service.models.Category;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.CategoryRepository;
import com.uni.product_service.repositories.ProductRepository;
import com.uni.product_service.specifications.CategorySpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductService productService;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Transactional
    public CategoryDto createCategory(final CreateCategoryDto categoryDto) {
        if (!categoryRepository.existsByName(categoryDto.name())) {
            final Category category = categoryMapper.toCategory(categoryDto);
            return categoryMapper.toCategoryDto(categoryRepository.save(category));
        } else {
            throw new CategoryNameAlreadyInUseException(categoryDto.name());
        }
    }

    public Page<CategoryDto> getCategories(final java.util.List<Long> ids,
                                           final String name,
                                           final Boolean availability,
                                           final int page,
                                           final int size) {

        final Sort sort = Sort.by(Sort.Direction.DESC, "id");
        final Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        final Specification<Category> spec = Specification.allOf(CategorySpecifications.hasIds(ids))
                .and(CategorySpecifications.hasName(name))
                .and(CategorySpecifications.isAvailable(availability));

        return categoryRepository.findAll(spec, pageable).map(categoryMapper::toCategoryDto);
    }

    @Transactional
    public CategoryDto updateCategory(final Long categoryId, final UpdateCategoryDto updateCategoryDto) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new NoSuchCategoryException(categoryId.toString()));
        categoryMapper.updateCategory(updateCategoryDto, category);
        return categoryMapper.toCategoryDto(categoryRepository.save(category));
    }

    public CategoryDto getCategory(final Long categoryId) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new NoSuchCategoryException(categoryId.toString()));
        return categoryMapper.toCategoryDto(category);
    }

    @Transactional
    public void changeCategoryStatus(final Long categoryId, final Boolean status) {
        final Category category = categoryRepository.findById(categoryId).orElseThrow(() -> new NoSuchCategoryException(categoryId.toString()));
        if (category.getIsActive().equals(status)) {
            return;
        }
        category.setIsActive(status);
        final List<Product> products = productRepository.findAllByCategoryId(categoryId);
        products.forEach(user -> productService.changeProductStatus(user.getId(), status));
        categoryRepository.save(category);
    }

}
