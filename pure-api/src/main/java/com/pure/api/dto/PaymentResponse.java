package com.pure.api.dto;

import com.pure.api.model.PaymentModel;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentResponse(
        Long id,
        Long orderId,
        String paymentMethod,
        BigDecimal amount,
        String paymentStatus,
        String transactionReference,
        LocalDateTime paymentDate
) {
    public static PaymentResponse from(PaymentModel p) {
        return new PaymentResponse(
                p.getId(),
                p.getOrder().getId(),
                p.getPaymentMethod().getCode(),
                p.getAmount(),
                p.getPaymentStatus().getCode(),
                p.getTransactionReference(),
                p.getPaymentDate()
        );
    }
}
