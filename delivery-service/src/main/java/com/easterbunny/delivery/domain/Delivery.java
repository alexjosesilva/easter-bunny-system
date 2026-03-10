package com.easterbunny.delivery.domain;

import com.easterbunny.shared.domain.enums.DeliveryPreference;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Document(collection = "deliveries")
public class Delivery {
    @Id
    private String id;
    private String orderId;
    private String childName;
    private String address;
    private String city;
    private String state;
    private DeliveryPreference preference;
    private DeliveryStatus status;
    private String assignedOperator;
    private LocalDateTime estimatedDeliveryDate;
    private LocalDateTime actualDeliveryDate;
    private String deliveryNotes;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum DeliveryStatus {
        PENDING,
        ASSIGNED,
        IN_TRANSIT,
        DELIVERED,
        FAILED
    }
}