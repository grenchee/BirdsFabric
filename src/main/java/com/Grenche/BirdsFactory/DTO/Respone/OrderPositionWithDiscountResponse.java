package com.Grenche.BirdsFactory.DTO.Respone;

import jakarta.persistence.Column;
import lombok.Data;


@Data
public class OrderPositionWithDiscountResponse {

    private Long orderPositionId;


    private String orderPositionName;


    private String orderPositionQuantity;


    private Float orderPositionPrice;


    private Float orderPositionSumma;


    private Integer fullDiscount;


    private Float summaWithDiscount;


    private String product;
}
