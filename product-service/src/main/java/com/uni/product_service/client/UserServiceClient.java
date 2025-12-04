package com.uni.product_service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "user-service", url = "${user.service.url}")
public interface UserServiceClient {

    @GetMapping("/api/user-service/users/check-company-employee")
    Boolean isCompanyEmployee(@RequestParam("email") String email, 
                             @RequestParam("companyId") Long companyId);

    @GetMapping("/api/user-service/users/company-id")
    Long getUserCompanyId(@RequestParam("email") String email);
}
