package com.pure.api.service;

import com.pure.api.dto.CartItemRequest;
import com.pure.api.dto.CartItemResponse;
import com.pure.api.dto.CartRequest;
import com.pure.api.model.CartItemModel;
import com.pure.api.model.ProductModel;
import com.pure.api.model.UserModel;
import com.pure.api.repository.CartItemRepository;
import com.pure.api.repository.ProductRepository;
import com.pure.api.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
public class CartService {

    private static final int MAX_QUANTITY = 99;

    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserService userService;
    private final ProductService productService;

    public CartService(CartItemRepository cartItemRepository, ProductRepository productRepository,
                       UserRepository userRepository, UserService userService, ProductService productService) {
        this.cartItemRepository = cartItemRepository;
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.userService = userService;
        this.productService = productService;
    }

    // Carrito guardado del usuario, solo con variantes activas
    @Transactional(readOnly = true)
    public List<CartItemResponse> findMine(String email) {
        UserModel user = userService.findByEmail(email);
        Map<Long, String> codes = productService.codesByVariantId();
        return cartItemRepository.findByUserIdOrderByIdAsc(user.getId()).stream()
                .filter(item -> item.getProduct().isActive())
                .map(item -> CartItemResponse.from(item, codes.get(item.getProduct().getId())))
                .toList();
    }

    // Reemplaza el carrito completo con lo que envia el navegador
    @Transactional
    public List<CartItemResponse> replace(String email, CartRequest request) {
        Long userId = userService.findByEmail(email).getId();

        // Suma cantidades repetidas de la misma variante
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (CartItemRequest item : request.items()) {
            quantities.merge(item.productId(), item.quantity(), (a, b) -> Math.min(MAX_QUANTITY, a + b));
        }

        cartItemRepository.deleteByUser(userId);
        if (!quantities.isEmpty()) {
            UserModel user = userRepository.getReferenceById(userId);
            Map<Long, ProductModel> products = new HashMap<>();
            productRepository.findByIdIn(quantities.keySet()).forEach(p -> products.put(p.getId(), p));
            List<CartItemModel> rows = new ArrayList<>();
            quantities.forEach((productId, quantity) -> {
                ProductModel product = products.get(productId);
                // Las variantes inexistentes o inactivas se ignoran
                if (product != null && product.isActive()) {
                    rows.add(new CartItemModel(user, product, quantity));
                }
            });
            cartItemRepository.saveAll(rows);
        }
        return findMine(email);
    }

    @Transactional
    public void clear(String email) {
        cartItemRepository.deleteByUser(userService.findByEmail(email).getId());
    }

    // Se usa al confirmar un pedido
    @Transactional
    public void clear(Long userId) {
        cartItemRepository.deleteByUser(userId);
    }
}
