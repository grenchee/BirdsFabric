package com.Grenche.BirdsFactory.DTO.Request;


import lombok.Data;

@Data
public class OrderUpdateStatusRequest {

    private Long orderId;

    private String status;
}
