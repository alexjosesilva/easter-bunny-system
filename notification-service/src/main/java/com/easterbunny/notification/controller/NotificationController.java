package com.easterbunny.notification.controller;

import com.easterbunny.notification.service.NotificationService;
import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.ApiResponse;
import com.easterbunny.shared.dto.OrderDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/order-status-change")
    public Mono<ResponseEntity<ApiResponse<Void>>> notifyOrderStatus(
            @RequestBody OrderDTO order,
            @RequestParam OrderStatus status) {
        return notificationService.notifyOrderStatusChange(order, status)
                .map(__ -> ResponseEntity.ok(ApiResponse.ok(null, "Notificação enviada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @PostMapping("/delivery-assignment")
    public Mono<ResponseEntity<ApiResponse<Void>>> notifyDeliveryAssignment(
            @RequestParam String orderId,
            @RequestParam String childName,
            @RequestParam String operator) {
        return notificationService.notifyDeliveryAssignment(orderId, childName, operator)
                .map(__ -> ResponseEntity.ok(ApiResponse.ok(null, "Notificação de atribuição enviada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }

    @PostMapping("/delivery-completed")
    public Mono<ResponseEntity<ApiResponse<Void>>> notifyDeliveryCompleted(
            @RequestParam String orderId,
            @RequestParam String childName) {
        return notificationService.notifyDeliveryCompleted(orderId, childName)
                .map(__ -> ResponseEntity.ok(ApiResponse.ok(null, "Notificação de entrega enviada")))
                .onErrorResume(e -> Mono.just(ResponseEntity.badRequest()
                        .body(ApiResponse.error(e.getMessage(), null))));
    }
}