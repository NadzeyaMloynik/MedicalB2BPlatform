package com.inno.userservice.specifications;

import com.inno.userservice.enums.CompanyType;
import com.inno.userservice.model.Company;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class CompanySpecifications {

    public static Specification<Company> hasIds(final List<Long> ids) {
        return (root, query, cb) -> ids == null || ids.isEmpty() ? null : root.get("id").in(ids);
    }

    public static Specification<Company> hasType(final String type) {
        return (root, query, cb) -> type == null ? null : cb.equal(root.get("type"), type);
    }

    public static Specification<Company> hasName(final String name) {
        return (root, query, cb) -> name == null ? null : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Company> isAvailable(final Boolean availability) {
        return (root, query, cb) -> availability == null ? null : cb.equal(root.get("availability"), availability);
    }

    public static Specification<Company> excludeAdminCompanies() {
        return (root, query, cb) -> cb.notEqual(root.get("type"), CompanyType.ADMIN);
    }

}
