package com.inno.userservice.repository;

import com.inno.userservice.model.Company;
import com.inno.userservice.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long>, JpaSpecificationExecutor<Company> {

    Optional<Company> findByName(String name);

    @Query("SELECT c FROM Company c WHERE c.id NOT IN " +
           "(SELECT DISTINCT u.company.id FROM User u WHERE u.role = 'ADMIN')")
    Page<Company> findCompaniesWithoutAdmins(Pageable pageable);

}
