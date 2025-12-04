package com.uni.product_service.mappers;

import com.uni.product_service.dtos.create.CreateProductDto;
import com.uni.product_service.dtos.out.ProductDto;
import com.uni.product_service.dtos.update.UpdateProductDto;
import com.uni.product_service.models.Product;
import org.mapstruct.*;

@Mapper(componentModel = "spring", uses = {ImageMapper.class, CategoryMapper.class})
public interface ProductMapper {

    ProductDto toDto(Product product);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "isActive", expression = "java(true)")
    Product toProduct(CreateProductDto createProductDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateProduct(UpdateProductDto dto, @MappingTarget Product product);

}
