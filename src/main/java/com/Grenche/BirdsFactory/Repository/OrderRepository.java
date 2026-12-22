package com.Grenche.BirdsFactory.Repository;

import com.Grenche.BirdsFactory.Entity.Company;
import com.Grenche.BirdsFactory.Entity.Enum.OrderStatus;
import com.Grenche.BirdsFactory.Entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByCompany(Company company);

    @Query(value = """
        SELECT DISTINCT o.* FROM orders o
        INNER JOIN order_order_status os ON o.orderid = os.order_orderid
        WHERE os.orderstatus = :status
        """, nativeQuery = true)
    List<Order> findByStatus(@Param("status") String status);


    List<Order> findByOrderStatus(Set<OrderStatus> orderStatus);

}
