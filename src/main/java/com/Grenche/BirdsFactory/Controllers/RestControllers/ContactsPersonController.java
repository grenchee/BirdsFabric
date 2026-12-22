package com.Grenche.BirdsFactory.Controllers.RestControllers;


import com.Grenche.BirdsFactory.DTO.Request.CompanyIdReuest;
import com.Grenche.BirdsFactory.DTO.Respone.ContactCompanyRespone;
import com.Grenche.BirdsFactory.Service.CompanyServise;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ContactsPersonController {


    @Autowired
    private CompanyServise companyServise;


    @PostMapping("/manager/companies/contacts")
    public ResponseEntity<List<ContactCompanyRespone>> loadingContactPersonManager(@RequestBody CompanyIdReuest companyIdReuest) {

        Long companyId = companyIdReuest.getCompanyId();
        List<ContactCompanyRespone> contactPersonData = companyServise.getContactPersonData(companyId);

        return ResponseEntity.ok(contactPersonData);
    }
}
