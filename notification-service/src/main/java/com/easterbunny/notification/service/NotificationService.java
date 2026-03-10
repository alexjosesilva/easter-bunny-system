package com.easterbunny.notification.service;

import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.OrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@Slf4j
public class NotificationService {

    public Mono<Void> notifyOrderStatusChange(OrderDTO order, OrderStatus newStatus) {
        return Mono.fromRunnable(() -> {
            String message = buildNotificationMessage(order, newStatus);
            log.info("Notificação enviada para pedido {}: {}", order.getId(), message);
            // Aqui você implementaria integração com email, SMS, push notification, etc.
            // sendEmail(order.getUserId(), message);
            // sendPushNotification(order.getUserId(), message);
        });
    }

    public Mono<Void> notifyDeliveryAssignment(String orderId, String childName, String operator) {
        return Mono.fromRunnable(() -> {
            String message = String.format(
                    "Sua entrega para %s foi atribuída ao operador: %s",
                    childName, operator
            );
            log.info("Notificação de atribuição enviada para pedido {}", orderId);
        });
    }

    public Mono<Void> notifyDeliveryCompleted(String orderId, String childName) {
        return Mono.fromRunnable(() -> {
            String message = String.format(
                    "Sua entrega de Páscoa para %s foi entregue! 🐰🥚",
                    childName
            );
            log.info("Notificação de conclusão enviada para pedido {}", orderId);
        });
    }

    private String buildNotificationMessage(OrderDTO order, OrderStatus status) {
        return switch (status) {
            case APPROVED -> String.format("Pedido de %s foi aprovado! 🎉", order.getChildName());
            case REJECTED -> String.format("Infelizmente, o pedido de %s foi rejeitado. Motivo: %s", 
                    order.getChildName(), order.getRejectionReason());
            case PROCESSING -> String.format("Seu pedido está sendo processado pela fábrica do Coelho! 🐰");
            case READY_TO_DELIVER -> String.format("Seu pedido está pronto para entrega!");
            case DELIVERED -> String.format("Seu presente de Páscoa foi entregue! Feliz Páscoa! 🥚");
            default -> String.format("Status do pedido atualizado: %s", status);
        };
    }
}