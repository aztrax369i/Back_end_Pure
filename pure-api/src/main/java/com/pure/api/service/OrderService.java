package com.pure.api.service;

import com.pure.api.dto.AdminOrderRequest;
import com.pure.api.dto.OrderItemRequest;
import com.pure.api.dto.OrderRequest;
import com.pure.api.dto.OrderResponse;
import com.pure.api.exception.BadRequestException;
import com.pure.api.exception.ConflictException;
import com.pure.api.exception.ResourceNotFoundException;
import com.pure.api.model.*;
import com.pure.api.repository.OrderRepository;
import com.pure.api.repository.PaymentRepository;
import com.pure.api.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class OrderService {

    private static final int MAX_UNITS = 99;

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final UserService userService;
    private final CartService cartService;
    private final ProductService productService;
    private final PaymentService paymentService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        PaymentRepository paymentRepository, UserService userService, CartService cartService,
                        ProductService productService, PaymentService paymentService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.userService = userService;
        this.cartService = cartService;
        this.productService = productService;
        this.paymentService = paymentService;
    }

    // Pedido desde la tienda, descuenta stock y vacia el carrito
    @Transactional
    public OrderResponse create(String email, OrderRequest request) {
        UserModel user = userService.findByEmail(email);
        OrderModel order = place(user, request.items(), request.shippingAddress().strip(), OrderStatus.PENDING);
        cartService.clear(user.getId());
        return toResponse(order, null);
    }

    // Historial del cliente autenticado
    @Transactional(readOnly = true)
    public List<OrderResponse> findMine(String email) {
        UserModel user = userService.findByEmail(email);
        return toResponses(orderRepository.findByUserIdOrderByIdDesc(user.getId()));
    }

    // Todos los pedidos para el panel
    @Transactional(readOnly = true)
    public List<OrderResponse> findAll() {
        return toResponses(orderRepository.findAllByOrderByIdDesc());
    }

    // Venta registrada en el panel a nombre de la cuenta de administrador
    @Transactional
    public OrderResponse createFromPanel(String adminEmail, AdminOrderRequest request) {
        UserModel admin = userService.findByEmail(adminEmail);
        String address = OrderResponse.PANEL_PREFIX + " | Cliente: " + request.customerName().strip();
        boolean paid = Boolean.TRUE.equals(request.paid());
        OrderModel order = place(admin, request.items(), truncate(address, 255),
                paid ? OrderStatus.PAID : OrderStatus.PENDING);
        PaymentModel payment = paymentService.register(order, PaymentMethod.CASH,
                paid ? PaymentStatus.COMPLETED : PaymentStatus.PENDING);
        return toResponse(order, payment);
    }

    // Acciones del panel sobre el pago y el envio
    @Transactional
    public OrderResponse changeStatus(Long id, String action) {
        OrderModel order = orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("El pedido no existe."));
        PaymentModel payment = paymentRepository.findFirstByOrderIdOrderByIdDesc(id).orElse(null);
        PaymentStatus paymentStatus = payment == null ? PaymentStatus.PENDING : payment.getPaymentStatus();
        OrderStatus status = order.getStatus();

        if (paymentStatus == PaymentStatus.FAILED || paymentStatus == PaymentStatus.REFUNDED
                || status == OrderStatus.DELIVERED) {
            throw new ConflictException("El pedido ya está cerrado y no admite cambios.");
        }
        boolean paid = paymentStatus == PaymentStatus.COMPLETED;

        switch (action) {
            case "PAY" -> {
                require(!paid, "El pedido ya está pagado.");
                payment = paymentService.complete(order, payment);
                if (status == OrderStatus.PENDING) {
                    order.setStatus(OrderStatus.PAID);
                }
            }
            case "SHIP" -> {
                require(paid && (status == OrderStatus.PAID || status == OrderStatus.PENDING),
                        "Solo se envían pedidos pagados y pendientes de envío.");
                order.setStatus(OrderStatus.SHIPPED);
            }
            case "DELIVER" -> {
                require(status == OrderStatus.SHIPPED, "Solo se entregan pedidos enviados.");
                order.setStatus(OrderStatus.DELIVERED);
            }
            case "RESCHEDULE" -> {
                require(paid && status == OrderStatus.CANCELLED, "Solo se reprograman envíos cancelados.");
                order.setStatus(OrderStatus.PAID);
            }
            case "CANCEL_SHIPPING" -> {
                require(paid && status != OrderStatus.CANCELLED, "El envío no se puede cancelar.");
                order.setStatus(OrderStatus.CANCELLED);
            }
            case "CANCEL_PAYMENT" -> {
                // Pagado se reembolsa, pendiente se marca como fallido y el stock regresa una sola vez
                payment = paymentService.cancel(order, payment, paid);
                order.setStatus(OrderStatus.CANCELLED);
                order.getItems().forEach(item ->
                        productRepository.increaseStock(item.getProduct().getId(), item.getQuantity()));
            }
            default -> throw new BadRequestException("Acción no válida.", "action");
        }
        orderRepository.save(order);
        return toResponse(order, payment);
    }

    // Crea el pedido con precios de la base de datos y descuento atomico de stock
    private OrderModel place(UserModel user, List<OrderItemRequest> items, String address, OrderStatus status) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (OrderItemRequest item : items) {
            quantities.merge(item.productId(), item.quantity(), Integer::sum);
        }
        for (Integer quantity : quantities.values()) {
            if (quantity > MAX_UNITS) {
                throw new BadRequestException("Máximo " + MAX_UNITS + " piezas por producto.", "items");
            }
        }

        Map<Long, ProductModel> products = new HashMap<>();
        productRepository.findByIdIn(quantities.keySet()).forEach(p -> products.put(p.getId(), p));

        OrderModel order = new OrderModel();
        order.setUser(user);
        order.setShippingAddress(address);
        order.setStatus(status);
        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : quantities.entrySet()) {
            ProductModel product = products.get(entry.getKey());
            if (product == null || !product.isActive()) {
                throw new ConflictException("Uno de los productos ya no está disponible. Actualiza tu carrito.",
                        "items");
            }
            int quantity = entry.getValue();
            // Si otro pedido tomo el stock antes, la actualizacion no afecta filas
            if (productRepository.decreaseStock(product.getId(), quantity) == 0) {
                throw new ConflictException(String.format("Stock insuficiente para %s %s, talla %s. Disponible: %d.",
                        product.getName(), product.getColor().getName(), product.getSize().getName(),
                        product.getStock()), "items");
            }
            OrderItemModel line = new OrderItemModel(product, quantity, product.getPrice());
            order.addItem(line);
            total = total.add(line.getSubtotal());
        }
        order.setTotal(total);
        return orderRepository.save(order);
    }

    private List<OrderResponse> toResponses(List<OrderModel> orders) {
        if (orders.isEmpty()) {
            return List.of();
        }
        List<Long> ids = orders.stream().map(OrderModel::getId).toList();
        // El primer pago de cada pedido en esta lista es el mas reciente
        Map<Long, PaymentModel> latest = new HashMap<>();
        paymentRepository.findByOrderIds(ids).forEach(p -> latest.putIfAbsent(p.getOrder().getId(), p));
        Map<Long, String> codes = productService.codesByVariantId();
        return orders.stream().map(o -> OrderResponse.from(o, latest.get(o.getId()), codes)).toList();
    }

    private OrderResponse toResponse(OrderModel order, PaymentModel payment) {
        return OrderResponse.from(order, payment, productService.codesByVariantId());
    }

    private void require(boolean condition, String message) {
        if (!condition) {
            throw new ConflictException(message);
        }
    }

    private String truncate(String value, int max) {
        return value.length() > max ? value.substring(0, max) : value;
    }
}
