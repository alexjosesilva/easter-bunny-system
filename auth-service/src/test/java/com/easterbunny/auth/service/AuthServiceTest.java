package com.easterbunny.auth.service;

import com.easterbunny.auth.domain.User;
import com.easterbunny.auth.repository.UserRepository;
import com.easterbunny.shared.domain.enums.UserRole;
import com.easterbunny.shared.dto.AuthRequest;
import com.easterbunny.shared.exception.UnauthorizedException;
import com.easterbunny.shared.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtTokenProvider jwtTokenProvider;

    @InjectMocks
    private AuthService authService;

    private User testUser;
    private AuthRequest validRequest;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id("1")
                .username("testuser")
                .password("hashedPassword123")
                .email("test@example.com")
                .role(UserRole.USER)
                .active(true)
                .build();

        validRequest = new AuthRequest("testuser", "password123");
    }

    @Test
    void testAuthenticateSuccess() {
        when(userRepository.findByUsername(validRequest.getUsername()))
                .thenReturn(Mono.just(testUser));
        when(passwordEncoder.matches(validRequest.getPassword(), testUser.getPassword()))
                .thenReturn(true);
        when(jwtTokenProvider.generateToken(testUser.getUsername(), testUser.getRole().toString()))
                .thenReturn("validToken");
        when(jwtTokenProvider.getExpirationTime())
                .thenReturn(86400000L);

        StepVerifier.create(authService.authenticate(validRequest))
                .expectNextMatches(response -> 
                    response.getToken().equals("validToken") &&
                    response.getUsername().equals("testuser") &&
                    response.getRole() == UserRole.USER
                )
                .verifyComplete();
    }

    @Test
    void testAuthenticateInvalidPassword() {
        when(userRepository.findByUsername(validRequest.getUsername()))
                .thenReturn(Mono.just(testUser));
        when(passwordEncoder.matches(validRequest.getPassword(), testUser.getPassword()))
                .thenReturn(false);

        StepVerifier.create(authService.authenticate(validRequest))
                .expectError(UnauthorizedException.class)
                .verify();
    }

    @Test
    void testAuthenticateUserNotFound() {
        when(userRepository.findByUsername(validRequest.getUsername()))
                .thenReturn(Mono.empty());

        StepVerifier.create(authService.authenticate(validRequest))
                .expectError(UnauthorizedException.class)
                .verify();
    }

    @Test
    void testAuthenticateInactiveUser() {
        testUser.setActive(false);
        when(userRepository.findByUsername(validRequest.getUsername()))
                .thenReturn(Mono.just(testUser));

        StepVerifier.create(authService.authenticate(validRequest))
                .expectError(UnauthorizedException.class)
                .verify();
    }

    @Test
    void testValidateToken() {
        when(jwtTokenProvider.validateToken("validToken"))
                .thenReturn(true);

        StepVerifier.create(authService.validateToken("validToken"))
                .expectNext(true)
                .verifyComplete();
    }

    @Test
    void testValidateInvalidToken() {
        when(jwtTokenProvider.validateToken("invalidToken"))
                .thenReturn(false);

        StepVerifier.create(authService.validateToken("invalidToken"))
                .expectNext(false)
                .verifyComplete();
    }
}