package com.Grenche.BirdsFactory.DTO.Respone;

import com.Grenche.BirdsFactory.Entity.Enum.DiscountStatus;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


@Data
public class DiscountListRespone {

    private Long discountId;

    private String discountName;


    private Integer discountPercentage;


    private String discountStartDate;


    private String discountEndDate;


    private String discountStatus;

}
