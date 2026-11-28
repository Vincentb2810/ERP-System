package com.nebenprojekt.backend.bestellung;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@PreAuthorize("hasAuthority('ORDER_READ')")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public List<OrderSummaryResponse> getAll() {
        return orderService.findAll();
    }

    @GetMapping("/{id}")
    public OrderDetailResponse getOne(@PathVariable Long id) {
        return orderService.findById(id);
    }
}
