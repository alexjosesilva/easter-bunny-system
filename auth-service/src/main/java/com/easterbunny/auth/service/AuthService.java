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

import java.time.LocalDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    public Mono<AuthResponse> authenticate(AuthRequest request) {
        return Mono.fromCallable(() -> userRepository.findByUsername(request.getUsername()))  // Converte Optional para Mono
                .switchIfEmpty(Mono.error(new UnauthorizedException("Usuário não encontrado")))
                .flatMap(optUser -> Mono.just(optUser.get()))  // Extrai User do Optional
                .flatMap(user -> {
                    if (!user.isActive()) {
                        return Mono.error(new UnauthorizedException("Usuário inativo"));
                    }

                    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
                        return Mono.error(new UnauthorizedException("Credenciais inválidas"));
                    }

                    String token = jwtTokenProvider.generateToken(
                            user.getUsername(),
                            user.getRole().name()  // .name() para enum
                    );

                    return Mono.just(AuthResponse.builder()
                            .token(token)
                            .username(user.getUsername())
                            .role(user.getRole().name())
                            .expiresIn(jwtTokenProvider.getExpirationTime())
                            .build());
                })
                .doOnError(e -> log.error("Erro na autenticação de {}: {}", request.getUsername(), e.getMessage()));
    }

    public Mono<AuthResponse> register(AuthRequest request, String email) {
        return Mono.defer(() -> Mono.fromCallable(() -> userRepository.findByUsername(request.getUsername())))
                .flatMap(optUser -> {
                    if (optUser.isPresent()) {
                        return Mono.<AuthResponse>error(new IllegalArgumentException("Usuário já existe"));
                    }
                    // Cria o usuário
                    User newUser = User.builder()
                            .id(UUID.randomUUID().toString())
                            .username(request.getUsername())
                            .email(email)
                            .password(passwordEncoder.encode(request.getPassword()))
                            .role(com.easterbunny.shared.domain.enums.UserRole.USER)
                            .active(true)
                            .createdAt(LocalDateTime.now())
                            .updatedAt(LocalDateTime.now())
                            .build();

                    return Mono.fromCallable(() -> userRepository.save(newUser))
                            .map(saved -> {
                                String token = jwtTokenProvider.generateToken(
                                        saved.getUsername(),
                                        saved.getRole().name()
                                );

                                return AuthResponse.builder()
                                        .token(token)
                                        .username(saved.getUsername())
                                        .role(saved.getRole().name())
                                        .expiresIn(jwtTokenProvider.getExpirationTime())
                                        .build();
                            });
                })
                .doOnSuccess(response -> log.info("Novo usuário registrado: {}", request.getUsername()))
                .doOnError(e -> log.error("Erro no registro de {}: {}", request.getUsername(), e.getMessage()));
    }

    // Método auxiliar opcional para validação de token
    public Mono<Boolean> validateToken(String token) {
        return Mono.fromCallable(() -> jwtTokenProvider.validateToken(token));
    }
}