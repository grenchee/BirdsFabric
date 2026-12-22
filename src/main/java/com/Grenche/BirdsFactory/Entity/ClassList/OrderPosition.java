package com.Grenche.BirdsFactory.Entity.ClassList;

import com.Grenche.BirdsFactory.Entity.Order;
import jakarta.persistence.*;
import lombok.Data;


@Data
@Entity
@Table(name = "orderPosition")
public class OrderPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderpositionid")
    private Long orderPositionId;

    @Column(name = "orderpositionname")
    private String orderPositionName;

    @Column(name = "orderpositionquantity")
    private String orderPositionQuantity;

    @Column(name = "orderpositionprice", length = 60)
    private Float orderPositionPrice;


    @Column(name = "orderpositionsumma")
    private Float orderPositionSumma;

    @Column(name = "product")
    private String product;


}
