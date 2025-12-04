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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("CategoryService Unit Tests")
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryMapper categoryMapper;

    @Mock
    private ProductService productService;

    @InjectMocks
    private CategoryService categoryService;

    private Category category;
    private CategoryDto categoryDto;
    private CreateCategoryDto createCategoryDto;
    private UpdateCategoryDto updateCategoryDto;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .isActive(true)
                .build();

        categoryDto = new CategoryDto(1L, "Electronics", true);

        createCategoryDto = new CreateCategoryDto("Electronics", true);

        updateCategoryDto = new UpdateCategoryDto("Updated Electronics", true);
    }

    @Test
    @DisplayName("Should create category successfully")
    void testCreateCategory_Success() {
        // Given
        when(categoryRepository.existsByName("Electronics")).thenReturn(false);
        when(categoryMapper.toCategory(any(CreateCategoryDto.class))).thenReturn(category);
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        when(categoryMapper.toCategoryDto(any(Category.class))).thenReturn(categoryDto);

        // When
        CategoryDto result = categoryService.createCategory(createCategoryDto);

        // Then
        assertNotNull(result);
        assertEquals("Electronics", result.name());
        verify(categoryRepository, times(1)).existsByName("Electronics");
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when category name already exists")
    void testCreateCategory_NameAlreadyExists() {
        // Given
        when(categoryRepository.existsByName("Electronics")).thenReturn(true);

        // When & Then
        assertThrows(CategoryNameAlreadyInUseException.class, () -> {
            categoryService.createCategory(createCategoryDto);
        });
        verify(categoryRepository, times(1)).existsByName("Electronics");
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should get categories with filters")
    @SuppressWarnings("unchecked")
    void testGetCategories() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Category> categoryPage = new PageImpl<>(List.of(category), pageable, 1);

        when(categoryRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(categoryPage);
        when(categoryMapper.toCategoryDto(any(Category.class))).thenReturn(categoryDto);

        // When
        Page<CategoryDto> result = categoryService.getCategories(null, null, null, 0, 10);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(categoryRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should get category by id")
    void testGetCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryMapper.toCategoryDto(category)).thenReturn(categoryDto);

        // When
        CategoryDto result = categoryService.getCategory(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when category not found")
    void testGetCategory_NotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCategoryException.class, () -> {
            categoryService.getCategory(1L);
        });
        verify(categoryRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should update category successfully")
    void testUpdateCategory_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(categoryRepository.save(any(Category.class))).thenReturn(category);
        when(categoryMapper.toCategoryDto(any(Category.class))).thenReturn(categoryDto);
        doNothing().when(categoryMapper).updateCategory(any(UpdateCategoryDto.class), any(Category.class));

        // When
        CategoryDto result = categoryService.updateCategory(1L, updateCategoryDto);

        // Then
        assertNotNull(result);
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryMapper, times(1)).updateCategory(any(UpdateCategoryDto.class), any(Category.class));
        verify(categoryRepository, times(1)).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent category")
    void testUpdateCategory_NotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCategoryException.class, () -> {
            categoryService.updateCategory(1L, updateCategoryDto);
        });
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should change category status and update all products")
    void testChangeCategoryStatus_Success() {
        // Given
        Product product1 = Product.builder().id(1L).build();
        Product product2 = Product.builder().id(2L).build();
        List<Product> products = List.of(product1, product2);

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productRepository.findAllByCategoryId(1L)).thenReturn(products);
        doNothing().when(productService).changeProductStatus(anyLong(), anyBoolean());

        // When
        categoryService.changeCategoryStatus(1L, false);

        // Then
        assertFalse(category.getIsActive());
        verify(categoryRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).findAllByCategoryId(1L);
        verify(productService, times(2)).changeProductStatus(anyLong(), eq(false));
        verify(categoryRepository, times(1)).save(category);
    }

    @Test
    @DisplayName("Should not update products when status is the same")
    void testChangeCategoryStatus_SameStatus() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        // When
        categoryService.changeCategoryStatus(1L, true);

        // Then
        verify(categoryRepository, times(1)).findById(1L);
        verify(productRepository, never()).findAllByCategoryId(anyLong());
        verify(productService, never()).changeProductStatus(anyLong(), anyBoolean());
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should throw exception when changing status of non-existent category")
    void testChangeCategoryStatus_NotFound() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchCategoryException.class, () -> {
            categoryService.changeCategoryStatus(1L, false);
        });
        verify(categoryRepository, times(1)).findById(1L);
        verify(categoryRepository, never()).save(any(Category.class));
    }
}

