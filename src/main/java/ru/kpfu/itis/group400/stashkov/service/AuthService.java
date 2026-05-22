//package ru.kpfu.itis.group400.stashkov.service;
//
//import io.jsonwebtoken.Claims;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.data.redis.core.StringRedisTemplate;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.core.userdetails.UsernameNotFoundException;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//import ru.kpfu.itis.group400.stashkov.dto.security.JwtRefreshRequest;
//import ru.kpfu.itis.group400.stashkov.dto.security.JwtRequest;
//import ru.kpfu.itis.group400.stashkov.dto.security.JwtResponse;
//import ru.kpfu.itis.group400.stashkov.entity.User;
//import ru.kpfu.itis.group400.stashkov.filter.JwtProvider;
//import ru.kpfu.itis.group400.stashkov.repository.UserRepository;
//
//import java.util.concurrent.TimeUnit;
//
//@Slf4j
//@Service
//@RequiredArgsConstructor
//public class AuthService {
//
//    private final JwtProvider jwtProvider;
//    private final UserRepository userRepository;
//    private final PasswordEncoder passwordEncoder;
//    private final StringRedisTemplate redisTemplate;
//
//    private static final String REFRESH_TOKEN_PREFIX = "refresh:";
//
//    public JwtResponse login(JwtRequest request) {
//        User user = userRepository.findByEmail(request.login())
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + request.login()));
//
//        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
//            throw new BadCredentialsException("Invalid password");
//        }
//        if (!user.isEnabled()) {
//            throw new BadCredentialsException("Account not verified. Please check your email.");
//        }
//
//        String accessToken = jwtProvider.generateAccessToken(user);
//        String refreshToken = jwtProvider.generateRefreshToken(user);
//        String email = user.getEmail();
//        String key = REFRESH_TOKEN_PREFIX + email;
//        redisTemplate.opsForValue().set(key, refreshToken, 1, TimeUnit.DAYS);
//        log.debug("User logged in: {}", email);
//        return new JwtResponse(accessToken, refreshToken);
//    }
//
//    public JwtResponse refresh(JwtRefreshRequest request) {
//        String refreshToken = request.token();
//        if (!jwtProvider.validateRefreshToken(refreshToken)) {
//            throw new BadCredentialsException("Invalid refresh token");
//        }
//        Claims claims = jwtProvider.getRefreshClaims(refreshToken);
//        String email = claims.getSubject();
//        String key = REFRESH_TOKEN_PREFIX + email;
//        String storedToken = redisTemplate.opsForValue().get(key);
//        if (storedToken == null || !storedToken.equals(refreshToken)) {
//            throw new BadCredentialsException("Refresh token expired or not found");
//        }
//        User user = userRepository.findByEmail(email)
//                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
//        String newAccessToken = jwtProvider.generateAccessToken(user);
//        String newRefreshToken = jwtProvider.generateRefreshToken(user);
//        redisTemplate.opsForValue().set(key, newRefreshToken, 1, TimeUnit.DAYS);
//        log.debug("Refreshed tokens for email: {}", email);
//        return new JwtResponse(newAccessToken, newRefreshToken);
//    }
//
//}
