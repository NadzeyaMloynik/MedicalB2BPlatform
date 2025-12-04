package com.inno.userservice.specifications;

import com.inno.userservice.enums.UserRole;
import com.inno.userservice.model.User;
import jakarta.persistence.criteria.Expression;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;

public class UserSpecifications {
    public static Specification<User> hasIds(final List<Long> ids) {
        return (root, query, cb) -> ids == null || ids.isEmpty() ? null : root.get("id").in(ids);
    }

    public static Specification<User> hasEmail(final String email) {
        return (root, query, cb) -> email == null ? null : cb.equal(root.get("email"), email);
    }

    public static Specification<User> hasRole(final UserRole role) {
        return (root, query, cb) -> role == null ? null : cb.equal(root.get("role"), role.name());
    }

    public static Specification<User> hasFullName(final String fullName) {
        return (root, query, cb) -> {
            if (fullName == null) return null;

            Expression<String> fullNameExpression = cb.concat(
                    cb.lower(root.get("name")),
                    cb.lower(root.get("surname"))
            );

            return cb.like(fullNameExpression, "%" + fullName.toLowerCase() + "%");
        };
    }

    public static Specification<User> hasCompany(final Long companyId) {
        return (root, query, cb) -> companyId == null ? null
                : cb.equal(root.get("company").get("id"), companyId);
    }

    public static Specification<User> isAvailable(final Boolean availability) {
        return (root, query, cb) -> availability == null ? null : cb.equal(root.get("availability"), availability);
    }
}
