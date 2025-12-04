package com.inno.userservice.service.impl;

import com.inno.userservice.enums.UserRole;
import com.inno.userservice.repository.UserRepository;
import com.inno.userservice.service.SecurityService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("securityService")
@RequiredArgsConstructor
public class SecurityServiceImpl implements SecurityService {

    private final UserRepository userRepository;

    @Override
    public boolean hasAccessToUserById(final Long id, final String email) {
        return userRepository.existsByIdAndEmail(id, email);
    }

    @Override
    public boolean hasAccessToUserByEmail(final String requestedEmail, final String authenticatedEmail) {
        return authenticatedEmail.equals(requestedEmail);
    }

    @Override
    public boolean hasCompanyDirectorAccess(final String email, final Long companyId) {
        return userRepository.existsByEmailAndCompanyIdAndRole(email, companyId, UserRole.DIRECTOR);
    }

    @Override
    public boolean hasUserAccessToReadCompany(String email, Long companyId) {
        return userRepository.existsByEmailAndCompanyId(email, companyId);
    }

}
