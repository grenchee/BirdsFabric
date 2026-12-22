package com.Grenche.BirdsFactory.Service;


import com.Grenche.BirdsFactory.DTO.Respone.CompanyRespone;
import com.Grenche.BirdsFactory.DTO.Respone.ContactCompanyRespone;
import com.Grenche.BirdsFactory.Entity.ClassList.CompanyContactPerson;
import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Repository.CompanyRepository;
import com.Grenche.BirdsFactory.Repository.ContactPersonRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class CompanyServise {

    @Autowired
    private CompanyRepository companyRepository;
    @Autowired
    private ContactPersonRepository contactPersonRepository;


    public List<CompanyRespone> getCompanyData() {
        List<Company> companyList = companyRepository.findAll();

        List<CompanyRespone> companyResponeList = new ArrayList<>();

        for (int i = 0; i < companyList.size(); i++) {
            Company company = companyList.get(i);
            CompanyRespone companyRespone = new CompanyRespone();
            companyRespone.setCompanyId(company.getCompanyID());
            companyRespone.setCompanyName(company.getCompanyName());
            companyRespone.setCompanyEnn(company.getCompanyENN());
            companyRespone.setCompanyAdress(company.getCompanyAdress());
            companyResponeList.add(companyRespone);
        }
        return companyResponeList;
    }


    public List<ContactCompanyRespone> getContactPersonData(Long companyId) {

        Optional<Company> company = companyRepository.findByCompanyID(companyId);
        if (company.isEmpty()) {
            List<ContactCompanyRespone> companyResponeList = new ArrayList<>();
            return companyResponeList;
        }
        List<CompanyContactPerson> contactPersonList = contactPersonRepository.findByCompany(company.get());
        List<ContactCompanyRespone> companyResponeList = new ArrayList<>();

        for (int i = 0; i < contactPersonList.size(); i++) {
            CompanyContactPerson companyContactPerson = contactPersonList.get(i);
            ContactCompanyRespone companyRespone = new ContactCompanyRespone();
            companyRespone.setName(companyContactPerson.getCompanyContactPersonName());
            companyRespone.setPhone(companyContactPerson.getCompanyContactPersonPhone());
            companyRespone.setEmail(companyContactPerson.getCompanyContactPersonEmail());
            companyResponeList.add(companyRespone);
        }

        return companyResponeList;
    }


    public Company loadingCompany(Long companyId) throws Exception {
        Optional<Company> companyOptional = companyRepository.findByCompanyID(companyId);
        if (companyOptional.isEmpty()) {
            Company companytrow = new Company();
            return companytrow;
        }
        Company company = companyOptional.get();
        return company;
    }
}
