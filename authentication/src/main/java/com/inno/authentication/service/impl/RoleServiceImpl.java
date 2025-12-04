package com.inno.authentication.service.impl;

import com.inno.authentication.dto.RoleCreationDto;
import com.inno.authentication.exception.RoleAlreadyUseException;
import com.inno.authentication.model.Role;
import com.inno.authentication.repositiry.RoleRepository;
import com.inno.authentication.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public void createRole(RoleCreationDto roleCreationDto) {
        if(roleRepository.findByRole(roleCreationDto.role()).isPresent()){
            throw new RoleAlreadyUseException(roleCreationDto.role());
        }
        roleRepository.save(Role.builder()
                .role(roleCreationDto.role())
                .build());
    }
}
