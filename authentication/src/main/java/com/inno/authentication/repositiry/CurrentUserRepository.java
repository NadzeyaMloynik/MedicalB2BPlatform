package com.inno.authentication.repositiry;

import com.inno.authentication.model.CurrentUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CurrentUserRepository extends JpaRepository<CurrentUser, Long> {

    @Query("SELECT u FROM CurrentUser u JOIN FETCH u.roles WHERE u.email = :email")
    Optional<CurrentUser> findByEmailWithRoles(String email);

    Optional<CurrentUser> findByEmail(String email);
}
