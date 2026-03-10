package com.easterbunny.auth.controller;

import com.easterbunny.auth.service.AuthService;
import com.easterbunny.shared.dto.ApiResponse;
import com.easterbunny.shared.dto.AuthRequest;
import com.easterbunny.shared.dto.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> login(@Valid @RequestBody AuthRequest request) {
        return authService.authenticate(request)
                .map(response -> ResponseEntity.ok(ApiResponse.ok(response, "Autenticação realizada com sucesso")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @PostMapping("/register")
    public Mono<ResponseEntity<ApiResponse<AuthResponse>>> register(
            @Valid @RequestBody AuthRequest request,
            @RequestParam String email) {
        return authService.register(request, email)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.ok(response, "Usuário registrado com sucesso")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/validate")
    public Mono<ResponseEntity<ApiResponse<Boolean>>> validateToken(@RequestHeader("Authorization") String authHeader) {
        String token = authHeader.replace("Bearer ", "");
        return authService.validateToken(token)
                .map(isValid -> ResponseEntity.ok(ApiResponse.ok(isValid, "Token validado")));
    }
}