package com.Grenche.BirdsFactory.DTO.Request.CreateOrder;

import com.Grenche.BirdsFactory.DTO.Respone.OrderListRespone;
import com.Grenche.BirdsFactory.DTO.parentDTO.OrderDto;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest extends OrderDto {

    private List<Integer> orderPositionIdListRequest;
}
