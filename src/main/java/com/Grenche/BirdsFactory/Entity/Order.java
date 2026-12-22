package com.Grenche.BirdsFactory.Entity;

import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import com.Grenche.BirdsFactory.Entity.Enum.OrderStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


@Data
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "orderid")
    private Long orderId;

    @ManyToOne
    @JoinColumn(name = "company")
    private Company company;

    @Column(name = "date_create")
    private LocalDate dateCreate;

    @Column(name = "date_delivery")
    private LocalDate dateDelivery;

    @Column(name = "adress")
    private String adress;


    @ElementCollection(targetClass = OrderStatus.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "order_order_status", joinColumns = @JoinColumn(name = "order_orderid"))
    @Column(name = "orderstatus")
    private Set<OrderStatus> orderStatus;

    @Column(name = "ordersumma")
    private Float orderSumma;


    @Column(name = "order_positions", columnDefinition = "Integer[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<Integer> orderPositions;

    @Column(name = "ordercomment")
    private String orderComment;



    public void InstallStartData() {
        this.dateCreate = LocalDate.now();
    }

}
