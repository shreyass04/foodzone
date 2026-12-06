package com.example.foodzone.service;

import com.example.foodzone.dto.PlaceOrderRequest;
import com.example.foodzone.entity.MenuItem;
import com.example.foodzone.entity.Order;
import com.example.foodzone.entity.OrderItem;
import com.example.foodzone.entity.OrderStatus;
import com.example.foodzone.repository.MenuItemRepository;
import com.example.foodzone.repository.OrderRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository, MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Transactional
    public Order placeOrder(Long userId, PlaceOrderRequest request) {
        Order order = new Order();
        order.setUserId(userId);
        double total = 0;

        for (PlaceOrderRequest.Item i : request.items()) {
            MenuItem menuItem = menuItemRepository.findById(i.menuItemId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                            "Menu item not found: " + i.menuItemId()));

            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setMenuItem(menuItem);
            oi.setQuantity(i.quantity());
            oi.setPrice(menuItem.getPrice());
            order.getItems().add(oi);

            total += menuItem.getPrice() * i.quantity();
        }

        order.setTotalAmount(total);
        return orderRepository.save(order);
    }

    public List<Order> getHistory(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Transactional
    public Order updateStatus(Long id, OrderStatus to) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
        OrderStatus from = order.getStatus();
        boolean ok = (from == OrderStatus.PLACED && (to == OrderStatus.PREPARING || to == OrderStatus.CANCELLED))
                || (from == OrderStatus.PREPARING && (to == OrderStatus.DELIVERED || to == OrderStatus.CANCELLED));
        if (!ok) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot change " + from + " to " + to);
        }
        order.setStatus(to);
        return orderRepository.save(order);
    }
}