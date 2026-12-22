package com.Grenche.BirdsFactory.DTO.Respone;


import lombok.Data;

import java.util.List;
@Data
public class OrderOformRespone {

    private String dateDelivery;

    private String adress;

    private String comment;

    private List<OrderPositionWithDiscountResponse> orderPositionWithDiscountResponses;
}
