package com.pure.api.service;

import com.pure.api.dto.PaymentRequest;
import com.pure.api.dto.PaymentResponse;
import com.pure.api.exception.BadRequestException;
import com.pure.api.exception.ConflictException;
import com.pure.api.exception.ResourceNotFoundException;
import com.pure.api.model.*;
import com.pure.api.repository.OrderRepository;
import com.pure.api.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

@Service
public class PaymentService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserService userService;

    public PaymentService(PaymentRepository paymentRepository, OrderRepository orderRepository,
                          UserService userService) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.userService = userService;
    }

    // Pago del cliente sobre un pedido propio
    @Transactional
    public PaymentResponse pay(String email, PaymentRequest request) {
        UserModel user = userService.findByEmail(email);
        OrderModel order = orderRepository.findById(request.orderId())
                .filter(o -> o.getUser().getId().equals(user.getId()))
                .orElseThrow(() -> new ResourceNotFoundException("El pedido no existe."));
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ConflictException("El pedido está cancelado.");
        }

        PaymentMethod method = PaymentMethod.fromCode(request.paymentMethod())
                .orElseThrow(() -> new BadRequestException("Método de pago no válido.", "paymentMethod"));
        PaymentModel latest = paymentRepository.findFirstByOrderIdOrderByIdDesc(order.getId()).orElse(null);
        if (latest != null && latest.getPaymentStatus() != PaymentStatus.PENDING) {
            throw new ConflictException("Este pedido ya tiene un pago registrado.");
        }

        // Pasarela simulada: tarjeta y PayPal se aprueban al momento, transferencia y efectivo quedan pendientes
        boolean instant = method == PaymentMethod.CARD || method == PaymentMethod.PAYPAL;
        PaymentModel payment = latest != null ? latest : new PaymentModel();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setAmount(order.getTotal());
        payment.setPaymentStatus(instant ? PaymentStatus.COMPLETED : PaymentStatus.PENDING);
        payment.setTransactionReference(reference(order));
        payment.setPaymentDate(LocalDateTime.now());
        if (instant && order.getStatus() == OrderStatus.PENDING) {
            order.setStatus(OrderStatus.PAID);
        }
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    // Pago creado junto con una venta del panel
    @Transactional
    public PaymentModel register(OrderModel order, PaymentMethod method, PaymentStatus status) {
        PaymentModel payment = new PaymentModel();
        payment.setOrder(order);
        payment.setPaymentMethod(method);
        payment.setAmount(order.getTotal());
        payment.setPaymentStatus(status);
        payment.setTransactionReference(reference(order));
        payment.setPaymentDate(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    // Cobro manual desde el panel
    @Transactional
    public PaymentModel complete(OrderModel order, PaymentModel payment) {
        if (payment == null) {
            return register(order, PaymentMethod.CASH, PaymentStatus.COMPLETED);
        }
        payment.setPaymentStatus(PaymentStatus.COMPLETED);
        payment.setPaymentDate(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    // Reembolso si estaba pagado, fallido si seguia pendiente
    @Transactional
    public PaymentModel cancel(OrderModel order, PaymentModel payment, boolean refund) {
        PaymentStatus status = refund ? PaymentStatus.REFUNDED : PaymentStatus.FAILED;
        if (payment == null) {
            return register(order, PaymentMethod.CASH, status);
        }
        payment.setPaymentStatus(status);
        return paymentRepository.save(payment);
    }

    // Referencia interna, por ejemplo PURE-12-8F3K2Q
    private String reference(OrderModel order) {
        String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(chars.charAt(RANDOM.nextInt(chars.length())));
        }
        return ("PURE-" + order.getId() + "-" + code).toUpperCase(Locale.ROOT);
    }
}
