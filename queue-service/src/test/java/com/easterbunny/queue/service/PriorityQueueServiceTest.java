package com.easterbunny.queue.service;

import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.DeliveryPreference;
import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.OrderDTO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.core.ReactiveZSetOperations;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PriorityQueueServiceTest {

    @Mock
    private ReactiveRedisTemplate<String, String> reactiveRedisTemplate;

    @Mock
    private ReactiveZSetOperations<String, String> zsetOps;

    private ObjectMapper objectMapper;

    @InjectMocks
    private PriorityQueueService queueService;

    private OrderDTO testOrder;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        
        testOrder = OrderDTO.builder()
                .id("order-1")
                .childName("João")
                .childAge(10)
                .city("Rio de Janeiro")
                .state("RJ")
                .wishList(Arrays.asList("Brinquedo"))
                .behaviorLevel(BehaviorLevel.GOOD)
                .deliveryPreference(DeliveryPreference.CHOCOLATE)
                .status(OrderStatus.IN_QUEUE)
                .priority(75)
                .build();

        when(reactiveRedisTemplate.opsForZSet()).thenReturn(zsetOps);
    }

    @Test
    void testAddToQueue() {
        when(zsetOps.add(anyString(), anyString(), any(Double.class)))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(queueService.addToQueue(testOrder))
                .verifyComplete();
    }

    @Test
    void testGetQueuedOrders() {
        String orderJson = "{\"id\":\"order-1\",\"childName\":\"João\"}";
        when(zsetOps.reverseRange(anyString(), any(Long.class), any(Long.class)))
                .thenReturn(Flux.just(orderJson));

        StepVerifier.create(queueService.getQueuedOrders())
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void testGetQueueSize() {
        when(zsetOps.size(anyString()))
                .thenReturn(Mono.just(5L));

        StepVerifier.create(queueService.getQueueSize())
                .expectNext(5L)
                .verifyComplete();
    }

    @Test
    void testRemoveFromQueue() {
        String orderJson = "{\"id\":\"order-1\",\"childName\":\"João\"}";
        when(zsetOps.reverseRange(anyString(), any(Long.class), any(Long.class)))
                .thenReturn(Flux.just(orderJson));
        when(zsetOps.remove(anyString(), anyString()))
                .thenReturn(Mono.just(1L));

        StepVerifier.create(queueService.removeFromQueue("order-1"))
                .verifyComplete();
    }
}