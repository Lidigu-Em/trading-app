package com.trading.orderservice.repository;

import com.trading.orderservice.dto.OrderRequest;
import com.trading.orderservice.entity.Order;

import java.util.List;

public interface OdService {
    Order placeOrder(String userId, OrderRequest request);

    Order getOrder(String orderId);

    List<Order> getMyOrders(String userId);

}
