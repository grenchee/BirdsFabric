package com.Grenche.BirdsFactory.Repository;


import com.Grenche.BirdsFactory.Module.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    //boolean existsByCompanyName(String CompanyName);
    Optional<Company> findByCompanyName(String CompanyName);
}
