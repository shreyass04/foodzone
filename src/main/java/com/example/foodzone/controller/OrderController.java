package com.example.foodzone.controller;

import com.example.foodzone.dto.PlaceOrderRequest;
import com.example.foodzone.entity.Order;
import com.example.foodzone.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "http://localhost:5173")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public Order placeOrder(@AuthenticationPrincipal Long userId,
                            @Valid @RequestBody PlaceOrderRequest request) {
        return orderService.placeOrder(userId, request);
    }

    @GetMapping
    public List<Order> history(@AuthenticationPrincipal Long userId) {
        return orderService.getHistory(userId);
    }
}