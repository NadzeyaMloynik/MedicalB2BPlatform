package com.uni.product_service.specifications;

import com.uni.product_service.models.Category;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class CategorySpecifications {

    public static Specification<Category> hasIds(final List<Long> ids) {
        return (root, query, cb) -> ids == null || ids.isEmpty() ? null : root.get("id").in(ids);
    }

    public static Specification<Category> hasName(final String name) {
        return (root, query, cb) -> name == null ? null : cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%");
    }

    public static Specification<Category> isAvailable(final Boolean availability) {
        return (root, query, cb) -> availability == null ? null : cb.equal(root.get("isActive"), availability);
    }

}
