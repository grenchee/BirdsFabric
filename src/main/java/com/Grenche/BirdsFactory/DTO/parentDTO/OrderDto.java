package com.Grenche.BirdsFactory.DTO.parentDTO;

import lombok.Data;

import java.time.LocalDate;

@Data
public class OrderDto {

    private String dateDelivery;

    private String adress;

    private String comment;
}
