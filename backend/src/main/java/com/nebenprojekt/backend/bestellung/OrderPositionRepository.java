package com.nebenprojekt.backend.bestellung;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderPositionRepository extends JpaRepository<OrderPosition, Long> {
    List<OrderPosition> findBySalesOrderId(Long salesOrderId);
}