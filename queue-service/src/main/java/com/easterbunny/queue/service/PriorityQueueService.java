package com.easterbunny.queue.service;

import com.easterbunny.shared.dto.OrderDTO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Range;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Comparator;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class PriorityQueueService {

    private final ReactiveRedisTemplate<String, String> reactiveRedisTemplate;
    private final ObjectMapper objectMapper;

    private static final String QUEUE_KEY = "orders:queue";
    private static final String QUEUE_PROCESSING_KEY = "orders:processing";

    public Mono<Void> addToQueue(OrderDTO order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);
            double score = order.getPriority() != null ? order.getPriority() : 50.0;
            
            return reactiveRedisTemplate.opsForZSet()
                    .add(QUEUE_KEY, orderJson, score)
                    .doOnSuccess(__ -> log.info("Pedido {} adicionado à fila com prioridade {}", order.getId(), score))
                    .then();
        } catch (JsonProcessingException e) {
            return Mono.error(new RuntimeException("Erro ao serializar pedido", e));
        }
    }

    public Flux<OrderDTO> getQueuedOrders() {
        return reactiveRedisTemplate.opsForZSet()
                .reverseRange(QUEUE_KEY, Range.closed(0L, 9L))
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, OrderDTO.class);
                    } catch (JsonProcessingException e) {
                        log.error("Erro ao desserializar pedido", e);
                        return null;
                    }
                })
                .filter(order -> order != null);
    }

    public Mono<OrderDTO> getNextInQueue() {
        return reactiveRedisTemplate.opsForZSet()
                .reverseRange(QUEUE_KEY, Range.closed(0L, 9L))
                .next()
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, OrderDTO.class);
                    } catch (JsonProcessingException e) {
                        throw new RuntimeException("Erro ao desserializar pedido", e);
                    }
                });
    }

    public Mono<Void> removeFromQueue(String orderId) {
        return getQueuedOrders()
                .filter(order -> order.getId().equals(orderId))
                .next()
                .flatMap(order -> {
                    try {
                        String orderJson = objectMapper.writeValueAsString(order);
                        return reactiveRedisTemplate.opsForZSet()
                                .remove(QUEUE_KEY, orderJson)
                                .doOnSuccess(__ -> log.info("Pedido {} removido da fila", orderId))
                                .then();
                    } catch (JsonProcessingException e) {
                        return Mono.error(new RuntimeException("Erro ao serializar pedido", e));
                    }
                });
    }

    public Mono<Long> getQueueSize() {
        return reactiveRedisTemplate.opsForZSet().size(QUEUE_KEY);
    }

    public Mono<Void> moveToProcessing(OrderDTO order) {
        try {
            String orderJson = objectMapper.writeValueAsString(order);
            return reactiveRedisTemplate.opsForZSet()
                    .add(QUEUE_PROCESSING_KEY, orderJson, System.currentTimeMillis())
                    .then(removeFromQueue(order.getId()))
                    .doOnSuccess(__ -> log.info("Pedido {} movido para processamento", order.getId()))
                    .then();
        } catch (JsonProcessingException e) {
            return Mono.error(new RuntimeException("Erro ao serializar pedido", e));
        }
    }

    public Flux<OrderDTO> getProcessingOrders() {
        return reactiveRedisTemplate.opsForZSet()
                .range(QUEUE_PROCESSING_KEY, Range.closed(0L, 9L))
                .map(json -> {
                    try {
                        return objectMapper.readValue(json, OrderDTO.class);
                    } catch (JsonProcessingException e) {
                        log.error("Erro ao desserializar pedido", e);
                        return null;
                    }
                })
                .filter(order -> order != null);
    }
}