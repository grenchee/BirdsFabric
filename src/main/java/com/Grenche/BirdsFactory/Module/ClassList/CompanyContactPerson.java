package com.Grenche.BirdsFactory.Module.ClassList;

import com.Grenche.BirdsFactory.Module.Company;
import jakarta.persistence.*;
import lombok.Data;


@Entity
@Data
@Table(name = "CompanyContactPerson")
public class CompanyContactPerson {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "CompanyContactPersonID")
    private Long CompanyContactPersonID;

    @Column(name = "CompanyContactPersonName")
    private String CompanyContactPersonName;

    @Column(name = "CompanyContactPersonPhone")
    private String CompanyContactPersonPhone;

    @Column(name = "CompanyContactPersonEmail")
    private String CompanyContactPersonEmail;

    @ManyToOne
    @JoinColumn(name = "company")
    private Company company;
}
