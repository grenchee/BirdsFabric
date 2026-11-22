package com.Grenche.BirdsFactory.DTO.Request;


import lombok.Data;

import java.util.List;

@Data
public class UserDataUpdateRequest {

    private String companyName;
    private String inn;
    private String address;
    private List<ContactDto> contacts;
}

