package com.easterbunny.validation.service;

import com.easterbunny.shared.domain.enums.BehaviorLevel;
import com.easterbunny.shared.dto.OrderDTO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
public class ValidationService {

    public Mono<ValidationResult> validateOrder(OrderDTO order) {
        return Mono.fromCallable(() -> {
            List<String> errors = new ArrayList<>();
            boolean isValid = true;

            // Validações de comportamento
            if (order.getBehaviorLevel() == BehaviorLevel.POOR) {
                errors.add("Pedidos de crianças com mau comportamento requerem análise especial");
            }

            // Validações de idade
            if (order.getChildAge() < 0 || order.getChildAge() > 120) {
                errors.add("Idade inválida");
                isValid = false;
            }

            // Validações de localização
            if (order.getCity() == null || order.getCity().isBlank()) {
                errors.add("Cidade é obrigatória");
                isValid = false;
            }

            // Validações de lista de desejos
            if (order.getWishList() == null || order.getWishList().isEmpty()) {
                errors.add("Lista de desejos não pode estar vazia");
                isValid = false;
            }

            if (order.getWishList().size() > 20) {
                errors.add("Lista de desejos não pode ter mais de 20 itens");
                isValid = false;
            }

            return new ValidationResult(isValid, errors);
        })
        .doOnSuccess(result -> {
            if (result.isValid()) {
                log.info("Pedido {} passou na validação", order.getId());
            } else {
                log.warn("Pedido {} falhou na validação: {}", order.getId(), result.getErrors());
            }
        });
    }

    public static class ValidationResult {
        private final boolean valid;
        private final List<String> errors;

        public ValidationResult(boolean valid, List<String> errors) {
            this.valid = valid;
            this.errors = errors;
        }

        public boolean isValid() {
            return valid;
        }

        public List<String> getErrors() {
            return errors;
        }
    }
}