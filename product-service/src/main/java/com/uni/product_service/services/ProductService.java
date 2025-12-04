package com.uni.product_service.services;

import com.uni.product_service.dtos.create.CreateProductDto;
import com.uni.product_service.dtos.out.ProductDto;
import com.uni.product_service.dtos.update.UpdateProductDto;
import com.uni.product_service.exceptions.categories.NoSuchCategoryException;
import com.uni.product_service.exceptions.products.NoSuchProductException;
import com.uni.product_service.mappers.ProductMapper;
import com.uni.product_service.models.Category;
import com.uni.product_service.models.Image;
import com.uni.product_service.models.Product;
import com.uni.product_service.repositories.CategoryRepository;
import com.uni.product_service.repositories.ProductRepository;
import com.uni.product_service.specifications.ProductSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ProductService {

    private static final float MARKUP_PERCENT = 0.07F;
    private final ImageService imageService;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final CategoryRepository categoryRepository;

    public Page<ProductDto> getProducts(
            final List<Long> ids,
            final Long companyId,
            final Long categoryId,
            final String name,
            final Boolean availability,
            final BigDecimal minPrice,
            final BigDecimal maxPrice,
            final int page,
            final int size
    ) {
        final Sort sort = Sort.by(Sort.Direction.DESC, "id");
        final Pageable pageable = PageRequest.of(Math.max(page, 0), Math.max(size, 1), sort);

        final Specification<Product> spec = Specification.allOf(ProductSpecifications.hasIds(ids))
                .and(ProductSpecifications.hasCompanyId(companyId))
                .and(ProductSpecifications.hasName(name))
                .and(ProductSpecifications.isAvailable(availability))
                .and(ProductSpecifications.hasCategoryId(categoryId))
                .and(ProductSpecifications.withMaxPrice(maxPrice))
                .and(ProductSpecifications.withMinPrice(minPrice));

        return productRepository.findAll(spec, pageable).map(productMapper::toDto);
    }

    @Transactional
    public ProductDto createProduct(final CreateProductDto createProductDto) {
        Product product = productMapper.toProduct(createProductDto);
        product.setPrice(generatePrice(createProductDto.netPrice()));

        Category category = categoryRepository.findById(createProductDto.categoryId())
                .orElseThrow(() -> new NoSuchCategoryException(createProductDto.categoryId().toString()));
        product.setCategory(category);

        if (createProductDto.imageUrls() != null && !createProductDto.imageUrls().isEmpty()) {
            List<Image> images = createProductDto.imageUrls().stream()
                    .map(url -> Image.builder()
                            .url(url)
                            .product(product)
                            .build())
                    .toList();
            product.setImages(images);
        }

        Product savedProduct = productRepository.save(product);

        return productMapper.toDto(savedProduct);
    }

    public ProductDto getProduct(final Long id) {
        final Product product = productRepository.findById(id).orElseThrow(() -> new NoSuchProductException(id.toString()));
        return productMapper.toDto(product);
    }

    @Transactional
    public void changeProductStatus(final Long productId, final boolean status) {
        final Product product = productRepository.findById(productId).orElseThrow(() -> new NoSuchProductException(productId.toString()));
        product.setIsActive(status);
        productRepository.save(product);
    }

    @Transactional
    public ProductDto updateProduct(final Long productId, final UpdateProductDto productDto) {
        final Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NoSuchProductException(productId.toString()));
        productMapper.updateProduct(productDto, product);
        if (productDto.netPrice() != null) {
            product.setPrice(generatePrice(productDto.netPrice()));
        }
        imageService.syncProductImages(product, productDto.images());
        return productMapper.toDto(productRepository.save(product));
    }

    private BigDecimal generatePrice(final BigDecimal netPrice) {
        return netPrice.add(netPrice.multiply(BigDecimal.valueOf(MARKUP_PERCENT)));
    }

}