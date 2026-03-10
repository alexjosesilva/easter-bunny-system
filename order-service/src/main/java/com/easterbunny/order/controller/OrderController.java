package com.easterbunny.order.controller;

import com.easterbunny.order.service.OrderService;
import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.ApiResponse;
import com.easterbunny.shared.dto.OrderDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Mono<ResponseEntity<ApiResponse<OrderDTO>>> createOrder(
            @Valid @RequestBody OrderDTO orderDTO,
            @RequestHeader("X-User-Id") String userId) {
        return orderService.createOrder(orderDTO, userId)
                .map(order -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.ok(order, "Pedido criado com sucesso")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<OrderDTO>>> getOrder(@PathVariable String id) {
        return orderService.getOrderById(id)
                .map(order -> ResponseEntity.ok(ApiResponse.ok(order, "Pedido encontrado")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/user/{userId}")
    public Mono<ResponseEntity<ApiResponse<Flux<OrderDTO>>>> getUserOrders(@PathVariable String userId) {
        Flux<OrderDTO> orders = orderService.getOrdersByUserId(userId);
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(orders, "Pedidos encontrados")));
    }

    @GetMapping("/status/{status}")
    public Mono<ResponseEntity<ApiResponse<Flux<OrderDTO>>>> getOrdersByStatus(@PathVariable OrderStatus status) {
        Flux<OrderDTO> orders = orderService.getOrdersByStatus(status);
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(orders, "Pedidos encontrados")));
    }

    @PutMapping("/{id}/status/{status}")
    public Mono<ResponseEntity<ApiResponse<OrderDTO>>> updateOrderStatus(
            @PathVariable String id,
            @PathVariable OrderStatus status,
            @RequestHeader("X-User-Id") String userId) {
        return orderService.updateOrderStatus(id, status, userId)
                .map(order -> ResponseEntity.ok(ApiResponse.ok(order, "Status atualizado")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @PutMapping("/{id}/reject")
    public Mono<ResponseEntity<ApiResponse<OrderDTO>>> rejectOrder(
            @PathVariable String id,
            @RequestParam String reason,
            @RequestHeader("X-User-Id") String userId) {
        return orderService.rejectOrder(id, reason, userId)
                .map(order -> ResponseEntity.ok(ApiResponse.ok(order, "Pedido rejeitado")))
                .onErrorResume(e -> Mono.just(ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/high-priority/list")
    public Mono<ResponseEntity<ApiResponse<Flux<OrderDTO>>>> getHighPriorityOrders() {
        Flux<OrderDTO> orders = orderService.getHighPriorityOrders();
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(orders, "Pedidos de alta prioridade")));
    }
}