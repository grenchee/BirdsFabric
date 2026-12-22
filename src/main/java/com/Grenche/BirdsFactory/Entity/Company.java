package com.Grenche.BirdsFactory.Entity;


import com.Grenche.BirdsFactory.Entity.ClassList.CompanyContactPerson;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;


@Entity
@Data
@Table(name = "Companies")
public class Company {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "companyID")
    private Long companyID;

    @Column(name = "companyName", unique = true)
    private String companyName;

    @Column(name = "companyENN", unique = true)
    private String companyENN;

    @Column(name = "companyAdress")
    private String companyAdress;

    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @ToString.Exclude
    private List<CompanyContactPerson> companyContactPersonList = new ArrayList<>();

}
