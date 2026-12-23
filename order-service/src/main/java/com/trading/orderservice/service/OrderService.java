package com.trading.orderservice.service;

import com.trading.orderservice.client.MarketDataClient;
import com.trading.orderservice.client.UserServiceClient;
import com.trading.orderservice.dto.MarketPriceResponse;
import com.trading.orderservice.dto.OrderPlacedEvent;
import com.trading.orderservice.dto.OrderRequest;
import com.trading.orderservice.dto.OrderStatusEvent;
import com.trading.orderservice.entity.Order;
import com.trading.orderservice.enums.OrderStatus;
import com.trading.orderservice.repository.OdService;
import com.trading.orderservice.repository.OrderRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderService implements OdService {
    private final OrderRepository orderRepository;
    private final UserServiceClient userServiceClient;
    private final MarketDataClient marketDataClient;
    private final KafkaTemplate<String, OrderPlacedEvent> orderPlacedKafkaTemplate;
    private final KafkaTemplate<String, OrderStatusEvent> orderStatusKafkaTemplate;
    private static final String ORDER_CREATED_TOPIC = "order.created";
    private static final String ORDER_EXECUTED_TOPIC = "order.executed";
    private static final String ORDER_FAILED_TOPIC = "order.failed";

    @Override
    public Order placeOrder(String userId, OrderRequest request) {
        String symbol = request.symbol()
                .trim()
                .toUpperCase(Locale.ROOT);
        log.info("Placing {} order for {} by user {}",
                request.type(), symbol, userId);
        // 1. Fetch stock price
        MarketPriceResponse marketPrice =
                marketDataClient.getStockPrice(symbol);
        if (marketPrice == null ||
                marketPrice.price() == null ||
                marketPrice.price().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalStateException(
                    "Invalid market price for " + symbol
            );
        }
        // 2. Calculate total amount
        BigDecimal currentPrice = marketPrice.price();
        BigDecimal totalAmount = currentPrice
                .multiply(BigDecimal.valueOf(request.quantity()))
                .setScale(2, RoundingMode.HALF_UP);
        // 3. Create and save PENDING order
        Order order = new Order();
        order.setUserid(userId);
        order.setSymbol(symbol);
        order.setType(request.type());
        order.setStatus(OrderStatus.PENDING);
        order.setQuantity(request.quantity());
        order.setPrice(currentPrice);
        order.setTotalAmount(totalAmount);
        Order savedOrder = orderRepository.save(order);

        // 4. Publish order.created event
        OrderPlacedEvent createdEvent = new OrderPlacedEvent(
                savedOrder.getId(),
                savedOrder.getUserid(),
                savedOrder.getSymbol(),
                savedOrder.getType(),
                savedOrder.getQuantity(),
                savedOrder.getPrice(),
                savedOrder.getTotalAmount(),
                savedOrder.getCreatedAt()
        );
        orderPlacedKafkaTemplate.send(
                ORDER_CREATED_TOPIC,
                savedOrder.getId(),
                createdEvent
        );
        // 5. Process wallet transaction
        try {
            switch (savedOrder.getType()) {
                case BUY -> userServiceClient.deductFunds(
                        savedOrder.getUserid(),
                        savedOrder.getTotalAmount()
                );
                case SELL -> userServiceClient.creditFunds(
                        savedOrder.getUserid(),
                        savedOrder.getTotalAmount()
                );
            }
            savedOrder.setStatus(OrderStatus.EXECUTED);
            savedOrder.setExecutedAt(LocalDateTime.now());
        } catch (FeignException ex) {

            log.error("Wallet transaction failed for order {}",
                    savedOrder.getId(), ex);
            savedOrder.setStatus(OrderStatus.FAILED);
            savedOrder.setFailureReason(
                    "Wallet transaction failed: HTTP " + ex.status()
            );
        }
        // 6. Save final order status
        Order updatedOrder = orderRepository.save(savedOrder);
        // 7. Publish final status event
        OrderStatusEvent statusEvent = new OrderStatusEvent(
                updatedOrder.getId(),
                updatedOrder.getUserid(),
                updatedOrder.getSymbol(),
                updatedOrder.getType(),
                updatedOrder.getQuantity(),
                updatedOrder.getPrice(),
                updatedOrder.getTotalAmount(),
                updatedOrder.getStatus(),
                updatedOrder.getFailureReason(),
                LocalDateTime.now()
        );
        String topic = updatedOrder.getStatus() == OrderStatus.EXECUTED
                ? ORDER_EXECUTED_TOPIC
                : ORDER_FAILED_TOPIC;
        orderStatusKafkaTemplate.send(
                topic,
                updatedOrder.getId(),
                statusEvent
        );
        return updatedOrder;
    }
    @Override
    public Order getOrder(String orderId) {

        return orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException(
                        "Order not found: " + orderId
                ));
    }
    @Override
    public List<Order> getMyOrders(String userId) {
        return orderRepository.findByUserid(userId);
    }
}

