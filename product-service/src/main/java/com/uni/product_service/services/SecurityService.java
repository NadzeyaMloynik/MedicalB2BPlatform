package com.uni.product_service.services;

import com.uni.product_service.client.UserServiceClient;
import com.uni.product_service.repositories.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service("securityService")
@RequiredArgsConstructor
public class SecurityService {

    private final UserServiceClient userServiceClient;
    private final ProductRepository productRepository;

    public boolean hasCompanyEmployeeAccess(String email, Long companyId) {
        try {
            return Boolean.TRUE.equals(userServiceClient.isCompanyEmployee(email, companyId));
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasAccessToProduct(String email, Long productId) {
        return productRepository.findById(productId)
                .map(product -> hasCompanyEmployeeAccess(email, product.getCompanyId()))
                .orElse(false);
    }

    public Long getUserCompanyId(String email) {
        try {
            return userServiceClient.getUserCompanyId(email);
        } catch (Exception e) {
            throw new RuntimeException("Failed to get user company ID", e);
        }
    }
}
