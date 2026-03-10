package com.easterbunny.order.service;

import com.easterbunny.order.domain.Order;
import com.easterbunny.order.repository.OrderRepository;
import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.OrderDTO;
import com.easterbunny.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

    private final OrderRepository orderRepository;

    public Mono<OrderDTO> createOrder(OrderDTO orderDTO, String userId) {
        Order order = Order.builder()
                .id(UUID.randomUUID().toString())
                .childName(orderDTO.getChildName())
                .childAge(orderDTO.getChildAge())
                .city(orderDTO.getCity())
                .state(orderDTO.getState())
                .wishList(orderDTO.getWishList())
                .behaviorLevel(orderDTO.getBehaviorLevel())
                .additionalNotes(orderDTO.getAdditionalNotes())
                .deliveryPreference(orderDTO.getDeliveryPreference())
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .userId(userId)
                .priority(calculatePriority(orderDTO.getBehaviorLevel()))
                .build();

        return orderRepository.save(order)
                .map(this::toDTO)
                .doOnSuccess(__ -> log.info("Novo pedido criado: {} para {}", order.getId(), order.getChildName()));
    }

    public Mono<OrderDTO> getOrderById(String id) {
        return orderRepository.findById(id)
                .map(this::toDTO)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Pedido não encontrado" + id)));
    }

    public Flux<OrderDTO> getOrdersByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status)
                .map(this::toDTO);
    }

    public Flux<OrderDTO> getOrdersByUserId(String userId) {
        return orderRepository.findByUserId(userId)
                .map(this::toDTO);
    }

    public Mono<OrderDTO> updateOrderStatus(String id, OrderStatus status, String approvedBy) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus(status);
                    order.setUpdatedAt(LocalDateTime.now());
                    if (approvedBy != null) {
                        order.setApprovedBy(approvedBy);
                    }
                    return orderRepository.save(order);
                })
                .map(this::toDTO)
                .doOnSuccess(__ -> log.info("Pedido {} atualizado para status: {}", id, status));
    }

    public Mono<OrderDTO> rejectOrder(String id, String rejectionReason, String rejectedBy) {
        return orderRepository.findById(id)
                .flatMap(order -> {
                    order.setStatus(OrderStatus.REJECTED);
                    order.setRejectionReason(rejectionReason);
                    order.setApprovedBy(rejectedBy);
                    order.setUpdatedAt(LocalDateTime.now());
                    return orderRepository.save(order);
                })
                .map(this::toDTO)
                .doOnSuccess(__ -> log.info("Pedido {} rejeitado", id));
    }

    public Flux<OrderDTO> getHighPriorityOrders() {
        return orderRepository.findByStatusAndMinPriority(OrderStatus.IN_QUEUE, 70)
                .map(this::toDTO);
    }

    private Integer calculatePriority(BehaviorLevel behaviorLevel) {
        return switch (behaviorLevel) {
            case EXCELENTE -> 100;
            case BOM        -> 75;
            case REGULAR    -> 50;
            case TRAVESSO   -> 25;
            default         -> 0;

        };
    }

    private OrderDTO toDTO(Order order) {
        return OrderDTO.builder()
                .id(order.getId())
                .childName(order.getChildName())
                .childAge(order.getChildAge())
                .city(order.getCity())
                .state(order.getState())
                .wishList(order.getWishList())
                .behaviorLevel(order.getBehaviorLevel())
                .additionalNotes(order.getAdditionalNotes())
                .deliveryPreference(order.getDeliveryPreference())
                .status(order.getStatus())
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .approvedBy(order.getApprovedBy())
                .rejectionReason(order.getRejectionReason())
                .priority(order.getPriority())
                .build();
    }
}