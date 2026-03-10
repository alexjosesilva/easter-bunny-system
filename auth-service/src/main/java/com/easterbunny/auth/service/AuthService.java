package com.easterbunny.auth.service;

import com.easterbunny.auth.domain.User;
import com.easterbunny.auth.repository.UserRepository;
import com.easterbunny.shared.dto.AuthRequest;
import com.easterbunny.shared.dto.AuthResponse;
import com.easterbunny.shared.exception.UnauthorizedException;
import com.easterbunny.shared.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public Mono<AuthResponse> authenticate(AuthRequest request) {
        return userRepository.findByUsername(request.getUsername())
                .flatMap(user -> {
                    if (!user.isActive()) {
                        return Mono.error(new UnauthorizedException("Usuário inativo"));
                    }
                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.error(new UnauthorizedException("Credenciais inválidas"));
                    }
                    
                    String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole().toString());
                    
                    return Mono.just(AuthResponse.builder()
                            .token(token)
                            .username(user.getUsername())
                            .role(user.getRole())
                            .expiresIn(jwtTokenProvider.getExpirationTime())
                            .build());
                })
                .switchIfEmpty(Mono.error(new UnauthorizedException("Usuário não encontrado")))
                .doOnError(e -> log.error("Erro na autenticação de {}: {}", request.getUsername(), e.getMessage()));
    }

    public Mono<AuthResponse> register(AuthRequest request, String email) {
        return userRepository.findByUsername(request.getUsername())
                .flatMap(__ -> Mono.error(new IllegalArgumentException("Usuário já existe")))
                .switchIfEmpty(
                    Mono.defer(() -> {
                        User newUser = User.builder()
                                .id(UUID.randomUUID().toString())
                                .username(request.getUsername())
                                .password(passwordEncoder.encode(request.getPassword()))
                                .email(email)
                                .role(com.easterbunny.shared.domain.enums.UserRole.USER)
                                .active(true)
                                .build();
                        
                        return userRepository.save(newUser);
                    })
                )
                .map(user -> {
                    String token = jwtTokenProvider.generateToken(user.getUsername(), user.getRole().toString());
                    return AuthResponse.builder()
                            .token(token)
                            .username(user.getUsername())
                            .role(user.getRole())
                            .expiresIn(jwtTokenProvider.getExpirationTime())
                            .build();
                })
                .doOnSuccess(__ -> log.info("Novo usuário registrado: {}", request.getUsername()));
    }

    public Mono<User> findByUsername(String username) {
        return userRepository.findByUsername(username);
    }

    public Mono<Boolean> validateToken(String token) {
        return Mono.fromCallable(() -> jwtTokenProvider.validateToken(token));
    }
}