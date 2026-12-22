package com.Grenche.BirdsFactory.Repository;


import com.Grenche.BirdsFactory.Entity.ClassList.CompanyContactPerson;
import com.Grenche.BirdsFactory.Entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContactPersonRepository extends JpaRepository<CompanyContactPerson, Long> {

    List<CompanyContactPerson> findByCompany(Company company);

    //boolean existsByCompanyContactPersonEmail(String name);
}
