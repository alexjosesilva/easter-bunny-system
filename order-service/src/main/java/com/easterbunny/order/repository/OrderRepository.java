package com.easterbunny.order.repository;

import com.easterbunny.order.domain.Order;
import com.easterbunny.shared.domain.enums.OrderStatus;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
    Flux<Order> findByStatus(OrderStatus status);
    Flux<Order> findByUserId(String userId);
    Flux<Order> findByCityAndState(String city, String state);
    
    @Query("{ 'status': ?0, 'priority': { $gte: ?1 } }")
    Flux<Order> findByStatusAndMinPriority(OrderStatus status, Integer minPriority);
}