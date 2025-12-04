package com.inno.userservice.repository;

import com.inno.userservice.enums.UserRole;
import com.inno.userservice.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long>, JpaSpecificationExecutor<User> {

    @Query("""
    SELECT u
    FROM User u WHERE u.id IN (:ids)
    """)
    List<User> findUsersByIds(@Param("ids") final List<Long> ids);

    @Query(value = "SELECT * FROM users u WHERE u.email = :email", nativeQuery = true)
    User findUserByEmail(@Param("email") final String email);

    List<User> findByCompanyId(final Long companyId);

    User findByRoleAndCompanyId(final UserRole role, final Long companyId);

    boolean existsByIdAndEmail(final Long id, final String email);

    boolean existsByCompanyIdAndRole(final Long companyId, final UserRole role);

    boolean existsByEmail(final String email);

    boolean existsByEmailAndCompanyIdAndRole(final String email, final Long companyId, final UserRole role);

    boolean existsByEmailAndCompanyId(final String email, final Long companyId);

}
