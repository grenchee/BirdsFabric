package com.Grenche.BirdsFactory.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ContactDto {
    private String name;

    private String phone;
    
    private String email;
}
