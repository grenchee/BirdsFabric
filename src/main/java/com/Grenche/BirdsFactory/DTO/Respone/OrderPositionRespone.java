package com.Grenche.BirdsFactory.DTO.Respone;

import lombok.Data;

@Data
public class OrderPositionRespone {

    private Long orderPositionId;

    private String orderPositionName;

    private String orderPositionQuantity;

    private Float orderPositionSumma;

    private Float orderPositionPrice;

    private String product;
}
