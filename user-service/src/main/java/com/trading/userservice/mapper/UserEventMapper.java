package com.trading.userservice.mapper;

import com.trading.userservice.dto.UserRegisteredEvent;
import com.trading.userservice.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserEventMapper {

    public UserRegisteredEvent toRegisteredEvent(User user) {
        return new UserRegisteredEvent(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getWalletBalance()
        );
    }
}
