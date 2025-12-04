package com.uni.product_service.annotations;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("hasRole('SELLER') and @securityService.hasCompanyEmployeeAccess(authentication.name, #companyId)")
public @interface CompanyEmployeeAccess {
}
