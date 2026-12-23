package com.trading.orderservice.entity;

import com.trading.orderservice.enums.OrderStatus;
import com.trading.orderservice.enums.OrderType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "orders")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @Column(nullable = false)
    private String userid;
    @Column(nullable = false)
    private String symbol;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderType type;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus status;
    @Column(nullable = false)
    private int quantity;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal totalAmount;
    private String failureReason;
    @CreationTimestamp
    private LocalDateTime createdAt;
    private LocalDateTime executedAt;


}
