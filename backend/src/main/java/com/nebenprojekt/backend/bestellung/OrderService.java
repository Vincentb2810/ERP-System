package com.nebenprojekt.backend.bestellung;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class OrderService {

    private final SalesOrderRepository orderRepository;

    public OrderService(SalesOrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderSummaryResponse> findAll() {
        return orderRepository.findAllWithCustomer().stream().map(OrderSummaryResponse::from).toList();
    }

    public List<OrderSummaryResponse> findByCustomer(Long customerId) {
        return orderRepository.findByCustomerWithCustomer(customerId).stream()
                .map(OrderSummaryResponse::from)
                .toList();
    }

    public OrderDetailResponse findById(Long id) {
        return orderRepository.findDetailById(id)
                .map(OrderDetailResponse::from)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Auftrag nicht gefunden"));
    }
}
