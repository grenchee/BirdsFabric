package com.Grenche.BirdsFactory.DTO.Request;

import com.Grenche.BirdsFactory.DTO.Respone.OrderOformRespone;
import lombok.Data;

import java.util.List;

@Data
public class OrderOformRequest {

    private Float orderSumma;

    private String dateDelivery;

    private String adress;

    private String comment;

    private List<Integer> orderPositionWithDiscountResponses;
}
