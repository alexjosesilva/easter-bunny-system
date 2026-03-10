package com.easterbunny.order.domain;

import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.DeliveryPreference;
import com.easterbunny.shared.domain.enums.OrderStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
@Document(collection = "orders")
public class Order {
    @Id
    private String id;
    private String childName;
    private Integer childAge;
    private String city;
    private String state;
    private List<String> wishList;
    private BehaviorLevel behaviorLevel;
    private String additionalNotes;
    private DeliveryPreference deliveryPreference;
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String approvedBy;
    private String rejectionReason;
    private Integer priority;
    private String userId;
}