package com.inno.userservice.annotations;


import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("@securityService.hasCompanyDirectorAccess(authentication.name, #companyId) or hasRole('ADMIN')")
public @interface CompanyDirectorAccess {
}
