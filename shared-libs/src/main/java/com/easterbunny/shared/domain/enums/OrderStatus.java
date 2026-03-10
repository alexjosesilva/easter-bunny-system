package com.easterbunny.shared.domain.enums;

public enum OrderStatus {
    PENDING,           // Aguardando análise
    IN_QUEUE,          // Na fila
    APPROVED,          // Aprovado
    REJECTED,          // Rejeitado
    PROCESSING,        // Em processamento
    READY_TO_DELIVER,  // Pronto para entrega
    DELIVERED,         // Entregue
    CANCELLED          // Cancelado
}