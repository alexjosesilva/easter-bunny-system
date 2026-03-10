package com.easterbunny.shared.dto;

import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.domain.enums.DeliveryPreference;
import com.easterbunny.shared.domain.enums.OrderStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class OrderDTO {
    private String id;
    
    @NotBlank(message = "Nome da criança é obrigatório")
    private String childName;
    
    @NotNull(message = "Idade é obrigatória")
    @Min(value = 0, message = "Idade deve ser >= 0")
    private Integer childAge;
    
    @NotBlank(message = "Cidade é obrigatória")
    private String city;
    
    @NotBlank(message = "Estado é obrigatório")
    private String state;
    
    @NotNull(message = "Lista de desejos é obrigatória")
    private List<String> wishList;
    
    @NotNull(message = "Nível de comportamento é obrigatório")
    private BehaviorLevel behaviorLevel;
    
    private String additionalNotes;
    
    @NotNull(message = "Preferência de entrega é obrigatória")
    private DeliveryPreference deliveryPreference;
    
    private OrderStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String approvedBy;
    private String rejectionReason;
    private Integer priority;
}