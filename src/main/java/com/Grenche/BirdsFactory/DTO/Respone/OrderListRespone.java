package com.Grenche.BirdsFactory.DTO.Respone;

import com.Grenche.BirdsFactory.DTO.parentDTO.OrderDto;
import lombok.Data;

import java.util.List;


@Data
public class OrderListRespone extends OrderDto {

    private Long orderID;

    private String nameCompany;

    private String dateCreate;

    private float summa;

    private String status;

}









