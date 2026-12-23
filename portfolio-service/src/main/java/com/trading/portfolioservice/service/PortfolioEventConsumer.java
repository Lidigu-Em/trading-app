package com.trading.portfolioservice.service;

import com.trading.portfolioservice.dto.OrderExecutedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class PortfolioEventConsumer {

    private final PortfolioService portfolioService;

    @KafkaListener(
            topics = "order-executed",
            groupId = "portfolio-service-group"
    )
    public void consumeOrderExecuted(OrderExecutedEvent event) {
        log.info("Received order executed event: {}", event);
        try {
            portfolioService.processOrder(event);
            log.info(
                    "Portfolio successfully updated for user: {}",
                    event.userId()
            );
        } catch (Exception ex) {
            log.error(
                    "Failed to update portfolio for order: {}",
                    event.orderId(),
                    ex
            );
            throw ex;
        }
    }
}
