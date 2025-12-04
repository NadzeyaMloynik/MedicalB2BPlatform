package com.inno.userservice.service;

public interface SecurityService {

    boolean hasAccessToUserById(Long userId, String email);

    boolean hasCompanyDirectorAccess(String email, Long companyId);

    boolean hasUserAccessToReadCompany(String email, Long companyId);

    boolean hasAccessToUserByEmail(String authenticatedEmail, String requestedEmail);

}
