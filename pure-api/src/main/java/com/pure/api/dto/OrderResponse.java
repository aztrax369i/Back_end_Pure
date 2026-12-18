package com.pure.api.dto;

import com.pure.api.model.OrderModel;
import com.pure.api.model.PaymentModel;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

public record OrderResponse(
        Long id,
        String code,
        String customer,
        String email,
        String origin,
        String date,
        BigDecimal total,
        String status,
        String paymentStatus,
        String paymentMethod,
        String shippingAddress,
        List<OrderItemResponse> items
) {
    // Prefijo con el que el panel guarda sus ventas en direccion_envio
    public static final String PANEL_PREFIX = "Venta en panel";
    private static final String CUSTOMER_MARK = "Cliente: ";

    public static OrderResponse from(OrderModel o, PaymentModel payment, Map<Long, String> productCodes) {
        String address = o.getShippingAddress();
        boolean panel = address != null && address.startsWith(PANEL_PREFIX);
        String customer = o.getUser().getFullName();
        if (panel && address.contains(CUSTOMER_MARK)) {
            customer = address.substring(address.indexOf(CUSTOMER_MARK) + CUSTOMER_MARK.length()).strip();
        }
        return new OrderResponse(
                o.getId(),
                String.format("PU-%04d", o.getId()),
                customer,
                o.getUser().getEmail(),
                panel ? "panel" : "store",
                o.getOrderDate() != null ? o.getOrderDate().toLocalDate().toString() : null,
                o.getTotal(),
                o.getStatus().getCode(),
                payment != null ? payment.getPaymentStatus().getCode() : null,
                payment != null ? payment.getPaymentMethod().getCode() : null,
                address,
                o.getItems().stream()
                        .map(item -> OrderItemResponse.from(item, productCodes.get(item.getProduct().getId())))
                        .toList()
        );
    }
}
