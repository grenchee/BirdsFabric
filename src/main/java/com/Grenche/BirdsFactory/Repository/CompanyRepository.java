package com.Grenche.BirdsFactory.Repository;


import com.Grenche.BirdsFactory.Entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    //boolean existsByCompanyName(String CompanyName);
    Optional<Company> findByCompanyName(String CompanyName);
    Optional<Company> findByCompanyID(Long companyID);

}
