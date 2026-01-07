package com.service.order.service;

import com.service.order.config.OrderRabbitMQConfig;
import com.service.order.dto.input.OrderRequest;
import com.service.order.entity.OrderCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);

    private final RabbitTemplate rabbitTemplate;

    public OrderService(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public OrderCreatedEvent createOrder(OrderRequest request) {
        log.info("Criando novo pedido para cliente: {}", request.customerId());

        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        List<OrderCreatedEvent.OrderItem> items = request.items().stream()
                .map(item -> new OrderCreatedEvent.OrderItem(
                        item.productId(),
                        item.productName(),
                        item.quantity(),
                        BigDecimal.valueOf(item.unitPrice())
                ))
                .collect(Collectors.toList());

        BigDecimal totalAmount = items.stream()
                .map(OrderCreatedEvent.OrderItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        OrderCreatedEvent event = new OrderCreatedEvent(
                orderId,
                request.customerId(),
                request.customerEmail(),
                items,
                totalAmount,
                request.paymentMethod(),
                request.shippingAddress()
        );

        log.info("Pedido criado: {} - Total: R$ {}", orderId, totalAmount);

        publishOrderCreatedEvent(event);

        return event;
    }

    private void publishOrderCreatedEvent(OrderCreatedEvent event) {
        try {
            log.info("Publicando evento order.created no RabbitMQ");

            rabbitTemplate.convertAndSend(
                    OrderRabbitMQConfig.EVENTS_EXCHANGE,
                    OrderRabbitMQConfig.ORDER_CREATED_KEY,
                    event
            );

            log.info("Evento publicado com sucesso! Routing key: {}",
                    OrderRabbitMQConfig.ORDER_CREATED_KEY);

        } catch (Exception e) {
            log.error("Erro ao publicar evento no RabbitMQ", e);
            throw new RuntimeException("Falha ao publicar evento", e);
        }
    }
}
