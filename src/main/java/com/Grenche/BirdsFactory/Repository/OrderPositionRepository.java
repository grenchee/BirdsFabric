package com.Grenche.BirdsFactory.Repository;

import com.Grenche.BirdsFactory.Entity.ClassList.OrderPosition;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface OrderPositionRepository extends JpaRepository<OrderPosition, Long> {

    Optional<OrderPosition> findByOrderPositionId(Long orderPositionId);
}
