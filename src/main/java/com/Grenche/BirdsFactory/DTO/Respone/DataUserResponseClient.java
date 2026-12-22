package com.Grenche.BirdsFactory.DTO.Respone;


import lombok.Data;

import java.util.List;

@Data
public class DataUserResponseClient {

   private String userName;


   private String email;


   private String companyName;


   private String inn;


   private String address;

   private List<ContactCompanyRespone> contactsResponse;
}
