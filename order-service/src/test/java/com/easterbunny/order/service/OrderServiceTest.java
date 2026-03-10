package com.easterbunny.order.service;

import com.easterbunny.order.domain.Order;
import com.easterbunny.order.repository.OrderRepository;
import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.DeliveryPreference;
import com.easterbunny.shared.domain.enums.OrderStatus;
import com.easterbunny.shared.dto.OrderDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderService orderService;

    private OrderDTO testOrderDTO;
    private Order testOrder;

    @BeforeEach
    void setUp() {
        testOrderDTO = OrderDTO.builder()
                .childName("Maria Silva")
                .childAge(8)
                .city("São Paulo")
                .state("SP")
                .wishList(Arrays.asList("Boneca", "Chocolates"))
                .behaviorLevel(BehaviorLevel.EXCELENTE)
                .additionalNotes("Criança muito educada")
                .deliveryPreference(DeliveryPreference.EXPRESSA)
                .build();

        testOrder = Order.builder()
                .id("1")
                .childName("Maria Silva")
                .childAge(8)
                .city("São Paulo")
                .state("SP")
                .wishList(Arrays.asList("Boneca", "Chocolates"))
                .behaviorLevel(BehaviorLevel.EXCELENTE)
                .additionalNotes("Criança muito educada")
                .deliveryPreference(DeliveryPreference.EXPRESSA)
                .status(OrderStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .priority(100)
                .build();
    }

    @Test
    void testCreateOrderSuccess() {
        when(orderRepository.save(any(Order.class)))
                .thenReturn(Mono.just(testOrder));

        StepVerifier.create(orderService.createOrder(testOrderDTO, "user123"))
                .expectNextMatches(order -> 
                    order.getChildName().equals("Maria Silva") &&
                    order.getStatus() == OrderStatus.PENDING &&
                    order.getPriority() == 100
                )
                .verifyComplete();

        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void testGetOrderById() {
        when(orderRepository.findById("1"))
                .thenReturn(Mono.just(testOrder));

        StepVerifier.create(orderService.getOrderById("1"))
                .expectNextMatches(order -> order.getId().equals("1"))
                .verifyComplete();
    }

    @Test
    void testGetOrderByIdNotFound() {
        when(orderRepository.findById("nonexistent"))
                .thenReturn(Mono.empty());

        StepVerifier.create(orderService.getOrderById("nonexistent"))
                .expectError()
                .verify();
    }

    @Test
    void testGetOrdersByStatus() {
        List<Order> orders = Arrays.asList(testOrder);
        when(orderRepository.findByStatus(OrderStatus.PENDING))
                .thenReturn(Flux.fromIterable(orders));

        StepVerifier.create(orderService.getOrdersByStatus(OrderStatus.PENDING))
                .expectNextCount(1)
                .verifyComplete();
    }

    @Test
    void testUpdateOrderStatus() {
        when(orderRepository.findById("1"))
                .thenReturn(Mono.just(testOrder));
        when(orderRepository.save(any(Order.class)))
                .thenReturn(Mono.just(testOrder.toBuilder().status(OrderStatus.APPROVED).build()));

        StepVerifier.create(orderService.updateOrderStatus("1", OrderStatus.APPROVED, "admin"))
                .expectNextMatches(order -> order.getStatus() == OrderStatus.APPROVED)
                .verifyComplete();
    }

    @Test
    void testRejectOrder() {
        when(orderRepository.findById("1"))
                .thenReturn(Mono.just(testOrder));
        when(orderRepository.save(any(Order.class)))
                .thenReturn(Mono.just(testOrder.toBuilder()
                        .status(OrderStatus.REJECTED)
                        .rejectionReason("Comportamento inadequado")
                        .build()));

        StepVerifier.create(orderService.rejectOrder("1", "Comportamento inadequado", "admin"))
                .expectNextMatches(order -> 
                    order.getStatus() == OrderStatus.REJECTED &&
                    order.getRejectionReason().equals("Comportamento inadequado")
                )
                .verifyComplete();
    }

    @Test
    void testPriorityCalculation() {
        OrderDTO excellentOrder = testOrderDTO.toBuilder()
                .behaviorLevel(BehaviorLevel.EXCELENTE)
                .build();
        when(orderRepository.save(any(Order.class)))
                .thenAnswer(invocation -> {
                    Order saved = (Order) invocation.getArgument(0);
                    return Mono.just(saved);
                });

        StepVerifier.create(orderService.createOrder(excellentOrder, "user123"))
                .expectNextMatches(order -> order.getPriority() == 100)
                .verifyComplete();
    }
}