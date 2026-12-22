package com.Grenche.BirdsFactory.Repository;


import com.Grenche.BirdsFactory.Entity.Discount;
import com.Grenche.BirdsFactory.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DiscountRepository extends JpaRepository<Discount, Long> {

    //List<Discount> findAll();

    Optional<Discount> findByDiscountId(Long discountId);

    @Query(value = """
    SELECT DISTINCT d.* FROM discount d
    INNER JOIN discount_discount_status ds ON d.discountid = ds.discount_discountid
    WHERE ds.discountstatus = 'ACTIVE'
    AND :positionId = ANY(d.discount_order_position_list)
    LIMIT 1
    """, nativeQuery = true)
    Optional<Discount> findActiveDiscountByPositionId(@Param("positionId") Integer positionId);


    @Query(value = """
        SELECT DISTINCT o.* FROM discount o
        INNER JOIN discount_discount_status os ON o.discountid = os.discount_discountid
        WHERE os.discountstatus = :status
        """, nativeQuery = true)
    List<Discount> findByStatus(@Param("status") String status);

}
