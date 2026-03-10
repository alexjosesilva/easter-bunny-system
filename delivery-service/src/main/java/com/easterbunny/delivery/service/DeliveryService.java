package com.easterbunny.delivery.service;

import com.easterbunny.delivery.domain.Delivery;
import com.easterbunny.delivery.repository.DeliveryRepository;
import com.easterbunny.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;

    public Mono<Delivery> createDelivery(String orderId, String childName, String address, 
                                         String city, String state) {
        Delivery delivery = Delivery.builder()
                .id(UUID.randomUUID().toString())
                .orderId(orderId)
                .childName(childName)
                .address(address)
                .city(city)
                .state(state)
                .status(Delivery.DeliveryStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        return deliveryRepository.save(delivery)
                .doOnSuccess(__ -> log.info("Entrega criada para pedido: {}", orderId));
    }

    public Mono<Delivery> assignOperator(String deliveryId, String operator) {
        return deliveryRepository.findById(deliveryId)
                .flatMap(delivery -> {
                    delivery.setAssignedOperator(operator);
                    delivery.setStatus(Delivery.DeliveryStatus.ASSIGNED);
                    delivery.setUpdatedAt(LocalDateTime.now());
                    return deliveryRepository.save(delivery);
                })
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("DELIVERY_NOT_FOUND", "Entrega não encontrada")))
                .doOnSuccess(__ -> log.info("Entrega {} atribuída ao operador: {}", deliveryId, operator));
    }

    public Mono<Delivery> updateDeliveryStatus(String deliveryId, Delivery.DeliveryStatus status) {
        return deliveryRepository.findById(deliveryId)
                .flatMap(delivery -> {
                    delivery.setStatus(status);
                    delivery.setUpdatedAt(LocalDateTime.now());
                    if (status == Delivery.DeliveryStatus.DELIVERED) {
                        delivery.setActualDeliveryDate(LocalDateTime.now());
                    }
                    return deliveryRepository.save(delivery);
                })
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("DELIVERY_NOT_FOUND", "Entrega não encontrada")))
                .doOnSuccess(__ -> log.info("Status da entrega {} atualizado para: {}", deliveryId, status));
    }

    public Mono<Delivery> getDeliveryById(String id) {
        return deliveryRepository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("DELIVERY_NOT_FOUND", "Entrega não encontrada")));
    }

    public Mono<Delivery> getDeliveryByOrderId(String orderId) {
        return deliveryRepository.findByOrderId(orderId)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("DELIVERY_NOT_FOUND", "Entrega não encontrada")));
    }

    public Flux<Delivery> getDeliveriesByOperator(String operator) {
        return deliveryRepository.findByAssignedOperator(operator);
    }

    public Flux<Delivery> getDeliveriesByStatus(Delivery.DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    public Flux<Delivery> getDeliveriesByLocation(String city, String state) {
        return deliveryRepository.findByCityAndState(city, state);
    }
}