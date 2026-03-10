package com.easterbunny.queue.controller;

import com.easterbunny.queue.service.PriorityQueueService;
import com.easterbunny.shared.dto.ApiResponse;
import com.easterbunny.shared.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/queue")
@RequiredArgsConstructor
public class QueueController {

    private final PriorityQueueService queueService;

    @PostMapping("/add")
    public Mono<ResponseEntity<ApiResponse<Void>>> addToQueue(@RequestBody OrderDTO order) {
        return queueService.addToQueue(order)
                .map(__ -> ResponseEntity.ok(ApiResponse.ok(null, "Pedido adicionado à fila")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/pending")
    public Mono<ResponseEntity<ApiResponse<Flux<OrderDTO>>>> getPendingOrders() {
        Flux<OrderDTO> orders = queueService.getQueuedOrders();
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(orders, "Pedidos na fila")));
    }

    @GetMapping("/next")
    public Mono<ResponseEntity<ApiResponse<OrderDTO>>> getNextOrder() {
        return queueService.getNextInQueue()
                .map(order -> ResponseEntity.ok(ApiResponse.ok(order, "Próximo pedido")))
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @GetMapping("/size")
    public Mono<ResponseEntity<ApiResponse<Long>>> getQueueSize() {
        return queueService.getQueueSize()
                .map(size -> ResponseEntity.ok(ApiResponse.ok(size, "Tamanho da fila")));
    }

    @PostMapping("/{orderId}/process")
    public Mono<ResponseEntity<ApiResponse<Void>>> moveToProcessing(@PathVariable String orderId) {
        return queueService.getQueuedOrders()
                .filter(order -> order.getId().equals(orderId))
                .next()
                .flatMap(queueService::moveToProcessing)
                .map(__ -> ResponseEntity.ok(ApiResponse.ok(null, "Pedido movido para processamento")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/processing")
    public Mono<ResponseEntity<ApiResponse<Flux<OrderDTO>>>> getProcessingOrders() {
        Flux<OrderDTO> orders = queueService.getProcessingOrders();
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(orders, "Pedidos em processamento")));
    }
}