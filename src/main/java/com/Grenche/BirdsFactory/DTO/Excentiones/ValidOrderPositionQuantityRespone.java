package com.Grenche.BirdsFactory.DTO.Excentiones;

import com.Grenche.BirdsFactory.DTO.Respone.OrderPositionRespone;
import lombok.Data;

import java.util.List;

@Data
public class ValidOrderPositionQuantityRespone{

    private String logBager;

    private List<OrderPositionRespone> orderPositionResponeList;
}
