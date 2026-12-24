package com.trading.userservice.service;

import com.trading.userservice.dto.*;
import com.trading.userservice.entity.User;
import com.trading.userservice.mapper.UserEventMapper;
import com.trading.userservice.mapper.UserMapper;
import com.trading.userservice.repository.UseService;
import com.trading.userservice.repository.UserRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.security.Key;
import java.util.Date;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService implements UseService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final UserMapper userMapper;
    private final UserEventMapper userEventMapper;

    private static final String USER_REGISTERED_TOPIC = "user.registered";
    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;
    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;
    @Value("${jwt.secret}")
    private String secret;

    @Override
    public AuthResponse register(RegisterRequest request) {

        log.info("Registering user: {}", request.email());
        if (userRepository.existsByEmail(request.email())) {
            throw new RuntimeException(
                    "Email already registered: " + request.email()
            );
        }
        User user = userMapper.toEntity(request);
        user.setPassword(passwordEncoder.encode(request.password()));
        User savedUser = userRepository.save(user);

        log.info("User registered: {}", savedUser.getId());
        // Convert User entity to Kafka event
        UserRegisteredEvent event =
                userEventMapper.toRegisteredEvent(savedUser);
        // Publish Kafka event
        kafkaTemplate.send(
                USER_REGISTERED_TOPIC,
                savedUser.getId(),
                event
        );
        String token = generateAccessToken(
                savedUser.getId(),
                savedUser.getEmail()
        );
        String refreshToken = generateRefreshToken(
                savedUser.getId()
        );
        return userMapper.toAuthResponse(
                savedUser,
                token,
                refreshToken
        );
    }
    private String generateAccessToken(String userId, String email) {

        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + accessTokenExpiration
        );

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    private String generateRefreshToken(String userId) {

        Date now = new Date();

        Date expiration = new Date(
                now.getTime() + refreshTokenExpiration
        );

        return Jwts.builder()
                .subject(userId)
                .issuedAt(now)
                .expiration(expiration)
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        log.info("Login attempt: {}", request.email());

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new RuntimeException(
                        "User not found: " + request.email()
                ));
        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new RuntimeException("Invalid email or password");
        }
        log.info("login successful: {}", user.getId());
        String token = generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = generateRefreshToken(user.getId());
        return userMapper.toAuthResponse(user, token, refreshToken);
    }
    /**
     * for feign calls by other services
     * @param userId
     * @return
     */
    @Override
    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found: " + userId
                ));

        return userMapper.mapToResponse(user);
    }
    @Override
    public UserResponse addFunds(String userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found: " + userId
                ));
        user.setWalletBalance(user.getWalletBalance().add(amount));
        User savedUser = userRepository.save(user);

        log.info("funds added: {} to user: {}", amount, userId);

        return userMapper.mapToResponse(savedUser);
    }

    @Override
    public UserResponse deductFunds(String userId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found: " + userId
                ));
        if (user.getWalletBalance().compareTo(amount)< 0){
            throw new RuntimeException("insufficient wallet balance");
        }
        user.setWalletBalance(user.getWalletBalance().subtract(amount));
        User savedUser = userRepository.save(user);

        log.info("funds deducted: {} to user: {}", amount, userId);
        return userMapper.mapToResponse(savedUser);
    }

    @Override
    public UserResponse creditFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException(
                        "User not found: " + userId
                ));
        user.setWalletBalance(user.getWalletBalance().add(amount));
        User savedUser = userRepository.save(user);

        log.info("funds credited: {} to user: {}", amount, userId);

        return userMapper.mapToResponse(savedUser);
    }

}
