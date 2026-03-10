package com.easterbunny.order.controller;

import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.DeliveryPreference;
import com.easterbunny.shared.dto.OrderDTO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.util.Arrays;

@SpringBootTest
@AutoConfigureWebTestClient
class OrderControllerIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Test
    void testCreateOrderIntegration() {
        OrderDTO orderDTO = OrderDTO.builder()
                .childName("Ana Silva")
                .childAge(7)
                .city("Belo Horizonte")
                .state("MG")
                .wishList(Arrays.asList("Boneca", "Livro"))
                .behaviorLevel(BehaviorLevel.EXCELENTE)
                .additionalNotes("Criança muito querida")
                .deliveryPreference(DeliveryPreference.EXPRESSA)
                .build();

        webTestClient.post()
                .uri("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .header("X-User-Id", "user-123")
                .bodyValue(orderDTO)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true)
                .jsonPath("$.data.childName").isEqualTo("Ana Silva");
    }

    @Test
    void testGetOrderNotFound() {
        webTestClient.get()
                .uri("/api/v1/orders/nonexistent")
                .header("X-User-Id", "user-123")
                .exchange()
                .expectStatus().isNotFound();
    }

    @Test
    void testGetHighPriorityOrders() {
        webTestClient.get()
                .uri("/api/v1/orders/high-priority/list")
                .header("X-User-Id", "user-123")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.success").isEqualTo(true);
    }
}