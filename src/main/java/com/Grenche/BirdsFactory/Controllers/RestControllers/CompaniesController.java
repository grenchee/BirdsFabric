package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Respone.CompanyRespone;
import com.Grenche.BirdsFactory.Service.CompanyServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CompaniesController {


    @Autowired
    private CompanyServise companyServise;

    @GetMapping("/manager/companies")
    public ResponseEntity<List<CompanyRespone>> loadingCompanyManager() {
        List<CompanyRespone> companyData = companyServise.getCompanyData();

        return ResponseEntity.ok(companyData);
    }
}
