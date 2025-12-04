package com.uni.product_service.mappers;

import com.uni.product_service.dtos.create.CreateCategoryDto;
import com.uni.product_service.dtos.out.CategoryDto;
import com.uni.product_service.dtos.update.UpdateCategoryDto;
import com.uni.product_service.models.Category;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryDto toCategoryDto(Category category);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "isActive", expression = "java(true)")
    Category toCategory(CreateCategoryDto createCategoryDto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateCategory(UpdateCategoryDto dto, @MappingTarget Category category);

}
