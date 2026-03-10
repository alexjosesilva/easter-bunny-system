package com.easterbunny.delivery.controller;

import com.easterbunny.delivery.domain.Delivery;
import com.easterbunny.delivery.service.DeliveryService;
import com.easterbunny.shared.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/deliveries")
@RequiredArgsConstructor
public class DeliveryController {

    private final DeliveryService deliveryService;

    @PostMapping
    public Mono<ResponseEntity<ApiResponse<Delivery>>> createDelivery(
            @RequestParam String orderId,
            @RequestParam String childName,
            @RequestParam String address,
            @RequestParam String city,
            @RequestParam String state) {
        return deliveryService.createDelivery(orderId, childName, address, city, state)
                .map(delivery -> ResponseEntity.status(HttpStatus.CREATED)
                        .body(ApiResponse.ok(delivery, "Entrega criada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<ApiResponse<Delivery>>> getDelivery(@PathVariable String id) {
        return deliveryService.getDeliveryById(id)
                .map(delivery -> ResponseEntity.ok(ApiResponse.ok(delivery, "Entrega encontrada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @GetMapping("/order/{orderId}")
    public Mono<ResponseEntity<ApiResponse<Delivery>>> getDeliveryByOrder(@PathVariable String orderId) {
        return deliveryService.getDeliveryByOrderId(orderId)
                .map(delivery -> ResponseEntity.ok(ApiResponse.ok(delivery, "Entrega encontrada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.notFound().build()));
    }

    @PutMapping("/{id}/assign")
    public Mono<ResponseEntity<ApiResponse<Delivery>>> assignOperator(
            @PathVariable String id,
            @RequestParam String operator) {
        return deliveryService.assignOperator(id, operator)
                .map(delivery -> ResponseEntity.ok(ApiResponse.ok(delivery, "Operador atribuído")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @PutMapping("/{id}/status")
    public Mono<ResponseEntity<ApiResponse<Delivery>>> updateStatus(
            @PathVariable String id,
            @RequestParam Delivery.DeliveryStatus status) {
        return deliveryService.updateDeliveryStatus(id, status)
                .map(delivery -> ResponseEntity.ok(ApiResponse.ok(delivery, "Status atualizado")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @GetMapping("/operator/{operator}")
    public Mono<ResponseEntity<ApiResponse<Flux<Delivery>>>> getByOperator(@PathVariable String operator) {
        Flux<Delivery> deliveries = deliveryService.getDeliveriesByOperator(operator);
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(deliveries, "Entregas encontradas")));
    }

    @GetMapping("/status/{status}")
    public Mono<ResponseEntity<ApiResponse<Flux<Delivery>>>> getByStatus(@PathVariable Delivery.DeliveryStatus status) {
        Flux<Delivery> deliveries = deliveryService.getDeliveriesByStatus(status);
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(deliveries, "Entregas encontradas")));
    }

    @GetMapping("/location")
    public Mono<ResponseEntity<ApiResponse<Flux<Delivery>>>> getByLocation(
            @RequestParam String city,
            @RequestParam String state) {
        Flux<Delivery> deliveries = deliveryService.getDeliveriesByLocation(city, state);
        return Mono.just(ResponseEntity.ok(ApiResponse.ok(deliveries, "Entregas encontradas")));
    }
}