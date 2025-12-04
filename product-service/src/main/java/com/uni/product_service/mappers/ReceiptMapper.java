package com.uni.product_service.mappers;

import com.uni.product_service.dtos.out.ReceiptDto;
import com.uni.product_service.models.Receipt;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReceiptMapper {

    ReceiptDto toDto(Receipt receipt);
}
