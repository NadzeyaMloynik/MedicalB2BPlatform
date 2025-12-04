package com.uni.product_service.services;

import com.uni.product_service.dtos.create.CreateProductDto;
import com.uni.product_service.dtos.out.ProductDto;
import com.uni.product_service.dtos.update.UpdateProductDto;
import com.uni.product_service.exceptions.products.NoSuchProductException;
import com.uni.product_service.mappers.ProductMapper;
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

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductService Unit Tests")
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private ImageService imageService;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private Category category;
    private CreateProductDto createProductDto;
    private ProductDto productDto;

    @BeforeEach
    void setUp() {
        category = Category.builder()
                .id(1L)
                .name("Electronics")
                .isActive(true)
                .build();

        product = Product.builder()
                .id(1L)
                .companyId(1L)
                .name("Test Product")
                .description("Test Description")
                .netPrice(new BigDecimal("100.00"))
                .price(new BigDecimal("107.00"))
                .sku("SKU-001")
                .stock(10)
                .isActive(true)
                .category(category)
                .build();

        createProductDto = new CreateProductDto(
                1L,
                "Test Product",
                "Test Description",
                new BigDecimal("100.00"),
                "SKU-001",
                10,
                1L,
                List.of("http://example.com/image1.jpg")
        );

        productDto = new ProductDto(
                1L,
                1L,
                "Test Product",
                "Test Description",
                new BigDecimal("100.00"),
                new BigDecimal("107.00"),
                "SKU-001",
                10,
                true,
                null,
                null
        );
    }

    @Test
    @DisplayName("Should get products with filters")
    @SuppressWarnings("unchecked")
    void testGetProducts() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);

        when(productRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(productPage);
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

        // When
        Page<ProductDto> result = productService.getProducts(
                null, null, null, null, null, null, null, 0, 10
        );

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        verify(productRepository, times(1)).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    @DisplayName("Should create product successfully")
    void testCreateProduct_Success() {
        // Given
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productMapper.toProduct(any(CreateProductDto.class))).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

        // When
        ProductDto result = productService.createProduct(createProductDto);

        // Then
        assertNotNull(result);
        verify(categoryRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productMapper, times(1)).toDto(any(Product.class));
    }

    @Test
    @DisplayName("Should create product with images")
    void testCreateProduct_WithImages() {
        // Given
        CreateProductDto dtoWithImages = new CreateProductDto(
                1L,
                "Test Product",
                "Test Description",
                new BigDecimal("100.00"),
                "SKU-001",
                10,
                1L,
                List.of("http://example.com/image1.jpg", "http://example.com/image2.jpg")
        );

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productMapper.toProduct(any(CreateProductDto.class))).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

        // When
        ProductDto result = productService.createProduct(dtoWithImages);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should calculate price with markup")
    void testCreateProduct_PriceCalculation() {
        // Given
        BigDecimal netPrice = new BigDecimal("100.00");
        BigDecimal expectedPrice = netPrice.add(netPrice.multiply(BigDecimal.valueOf(0.07F)));

        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));
        when(productMapper.toProduct(any(CreateProductDto.class))).thenReturn(product);
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product savedProduct = invocation.getArgument(0);
            assertEquals(expectedPrice, savedProduct.getPrice());
            return savedProduct;
        });
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);

        // When
        productService.createProduct(createProductDto);

        // Then
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should get product by id")
    void testGetProduct_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productMapper.toDto(product)).thenReturn(productDto);

        // When
        ProductDto result = productService.getProduct(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should throw exception when product not found")
    void testGetProduct_NotFound() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchProductException.class, () -> {
            productService.getProduct(1L);
        });
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    @DisplayName("Should change product status")
    void testChangeProductStatus_Success() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);

        // When
        productService.changeProductStatus(1L, false);

        // Then
        assertFalse(product.getIsActive());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("Should throw exception when changing status of non-existent product")
    void testChangeProductStatus_ProductNotFound() {
        // Given
        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchProductException.class, () -> {
            productService.changeProductStatus(1L, false);
        });
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should update product successfully")
    void testUpdateProduct_Success() {
        // Given
        UpdateProductDto updateDto = new UpdateProductDto(
                "Updated Product",
                "Updated Description",
                new BigDecimal("150.00"),
                "SKU-002",
                20,
                1L,
                null
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(product);
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);
        doNothing().when(productMapper).updateProduct(any(UpdateProductDto.class), any(Product.class));
        doNothing().when(imageService).syncProductImages(any(Product.class), any());

        // When
        ProductDto result = productService.updateProduct(1L, updateDto);

        // Then
        assertNotNull(result);
        verify(productRepository, times(1)).findById(1L);
        verify(productMapper, times(1)).updateProduct(any(UpdateProductDto.class), any(Product.class));
        verify(imageService, times(1)).syncProductImages(any(Product.class), any());
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    @DisplayName("Should throw exception when updating non-existent product")
    void testUpdateProduct_ProductNotFound() {
        // Given
        UpdateProductDto updateDto = new UpdateProductDto(
                "Updated Product",
                null,
                null,
                null,
                0,
                null,
                null
        );

        when(productRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(NoSuchProductException.class, () -> {
            productService.updateProduct(1L, updateDto);
        });
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Should recalculate price when netPrice is updated")
    void testUpdateProduct_RecalculatePrice() {
        // Given
        BigDecimal newNetPrice = new BigDecimal("200.00");
        BigDecimal expectedPrice = newNetPrice.add(newNetPrice.multiply(BigDecimal.valueOf(0.07F)));

        UpdateProductDto updateDto = new UpdateProductDto(
                null,
                null,
                newNetPrice,
                null,
                0,
                null,
                null
        );

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenAnswer(invocation -> {
            Product savedProduct = invocation.getArgument(0);
            assertEquals(expectedPrice, savedProduct.getPrice());
            return savedProduct;
        });
        when(productMapper.toDto(any(Product.class))).thenReturn(productDto);
        doNothing().when(productMapper).updateProduct(any(UpdateProductDto.class), any(Product.class));
        doNothing().when(imageService).syncProductImages(any(Product.class), any());

        // When
        productService.updateProduct(1L, updateDto);

        // Then
        verify(productRepository, times(1)).save(any(Product.class));
    }
}

