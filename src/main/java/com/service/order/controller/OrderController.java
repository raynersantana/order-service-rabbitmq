package com.service.order.controller;

import com.service.order.dto.input.OrderRequest;
import com.service.order.entity.OrderCreatedEvent;
import com.service.order.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createOrder(@RequestBody OrderRequest request) {

        if (request.customerId() == null || request.customerId().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "customerId é obrigatório"));
        }

        if (request.items() == null || request.items().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "items não pode estar vazio"));
        }

        OrderCreatedEvent event = orderService.createOrder(request);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Pedido criado com sucesso!");
        response.put("orderId", event.getOrderId());
        response.put("totalAmount", event.getTotalAmount());
        response.put("status", "PROCESSING");
        response.put("info", "Seu pedido está sendo processado por nossos serviços");

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
