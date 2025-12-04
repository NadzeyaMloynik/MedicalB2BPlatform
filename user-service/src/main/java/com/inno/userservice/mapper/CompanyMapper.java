package com.inno.userservice.mapper;

import com.inno.userservice.dto.createdtos.CompanyCreateDto;
import com.inno.userservice.dto.outdtos.CompanyDto;
import com.inno.userservice.dto.outdtos.CompanyLimitDto;
import com.inno.userservice.dto.updatedtos.CompanyUpdateDto;
import com.inno.userservice.model.Company;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", uses = {UserMapper.class})
public interface CompanyMapper {
    CompanyDto toDto(Company company);

    CompanyLimitDto toLimitDto(Company company);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    Company toEntity(CompanyCreateDto dto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "users", ignore = true)
    @Mapping(source = "contact_email", target = "contactEmail")
    @Mapping(source = "logo_url", target = "logoUrl")
    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateCompany(CompanyUpdateDto dto, @MappingTarget Company company);

    List<CompanyDto> toDtoList(List<Company> companies);
}
