package com.trading.userservice.mapper;


import com.trading.userservice.dto.AuthResponse;
import com.trading.userservice.dto.RegisterRequest;
import com.trading.userservice.dto.UserResponse;
import com.trading.userservice.entity.User;
import org.springframework.stereotype.Service;

@Service
public class UserMapper {

    public User toEntity(RegisterRequest request) {

        User user = new User();
        //user.setId(user.getId());
        user.setFirstName(request.firstname());
        user.setLastName(request.lastname());
        user.setEmail(request.email());
        user.setWalletBalance(request.initialDeposit());
//        user.setStatus(user.getStatus());
//        user.setCreatedAt(user.getCreatedAt());

        return user;
    }
    public UserResponse mapToResponse(
            User user
    ) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getWalletBalance(),
                user.getStatus(),
                user.getCreatedAt()
        );
    }
    public AuthResponse toAuthResponse(
            User user,
            String accessToken,
            String refreshToken
    ) {

        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getWalletBalance(),
                accessToken,
                refreshToken,
                "Bearer"
        );
    }


}