package com.Grenche.BirdsFactory.DTO.Request;


import com.Grenche.BirdsFactory.Entity.Enum.DiscountStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Data
public class DiscountCreateRequest {


    private String discountName;


    private List<Integer> discountOrderPositionList;


    private Integer discountPercentage;


    private String discountStartDate;


    private String discountEndDate;



}
