package com.Grenche.BirdsFactory.Entity;

import com.Grenche.BirdsFactory.Entity.Enum.DiscountStatus;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;


@Data
@Entity
@Table(name = "discount")
public class Discount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "discountid")
    private Long discountId;

    @Column(name = "discount_name")
    private String discountName;

    @Column(name = "discount_order_position_list", columnDefinition = "Integer[]")
    @JdbcTypeCode(SqlTypes.ARRAY)
    private List<Integer> discountOrderPositionList;

    @Column(name = "discount_percentage")
    private Integer discountPercentage;

    @Column(name = "discount_start_date")
    private LocalDate discountStartDate;

    @Column(name = "discount_end_date")
    private LocalDate discountEndDate;

    @ElementCollection(targetClass = DiscountStatus.class)
    @Enumerated(EnumType.STRING)
    @CollectionTable(name = "discount_discount_status", joinColumns = @JoinColumn(name = "discount_discountid"))
    @Column(name = "discountstatus")
    private Set<DiscountStatus> discountStatus;
}
