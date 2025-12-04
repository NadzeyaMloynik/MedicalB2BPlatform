package com.uni.product_service.mappers;

import com.uni.product_service.dtos.out.ImageDto;
import com.uni.product_service.models.Image;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ImageMapper {

    ImageDto toDto(Image image);

    List<ImageDto> toDtoList(List<Image> images);

}
