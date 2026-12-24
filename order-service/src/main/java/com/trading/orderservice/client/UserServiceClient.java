package com.trading.orderservice.client;

import com.trading.orderservice.dto.UserResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

@FeignClient(name = "user-service")
public interface UserServiceClient {

    @GetMapping("/api/v1/users/{userId}")
    UserResponse getUserById(
            @PathVariable("userId") String userId
    );

    @PostMapping("/api/v1/users/{userId}/funds/deduct")
    UserResponse deductFunds(
            @PathVariable("userId") String userId,
            @RequestParam("amount") BigDecimal amount
    );

    @PostMapping("/api/v1/users/{userId}/funds/credit")
    UserResponse creditFunds(
            @PathVariable("userId") String userId,
            @RequestParam("amount") BigDecimal amount
    );
}
