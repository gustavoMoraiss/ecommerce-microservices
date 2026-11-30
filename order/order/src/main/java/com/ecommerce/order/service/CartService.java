package com.ecommerce.order.service;

import com.ecommerce.order.dto.CartItemRequest;
import com.ecommerce.order.model.CartItem;
import com.ecommerce.order.repository.CartItemRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartItemRepository cartItemRepository;

    public boolean addToCart(String userId, CartItemRequest cartItemRequest) {
//        Optional<Product> productOpt = productRepository.findById(cartItemRequest.getProductId());
//
//        if (productOpt.isEmpty()) return false;
//        if (productOpt.get().getStockQuantity() < cartItemRequest.getQuantity()) return false;
//
//        Optional<User> userOpt = userRepository.findById(Long.valueOf(userId));
//
//        if (userOpt.isEmpty()) return false;

        Optional<CartItem> existingCartItemOpt = cartItemRepository.findByUserIdAndProductId(userId, cartItemRequest.getProductId());
        if (existingCartItemOpt.isPresent()) {
            CartItem cartItem = existingCartItemOpt.get();
            cartItem.setQuantity(cartItem.getQuantity() + cartItemRequest.getQuantity());
            cartItem.setPrice(BigDecimal.valueOf(1000));
            cartItemRepository.save(cartItem);
            return true;
        }
        CartItem cartItem = new CartItem();
        cartItem.setUserId(userId);
        cartItem.setProductId(cartItemRequest.getProductId());
        cartItem.setQuantity(cartItemRequest.getQuantity());
        cartItem.setPrice(BigDecimal.valueOf(1000));
        cartItemRepository.save(cartItem);
        return true;
    }

    public boolean deleteItemFromCart(String userId, String productId) {
        Optional<CartItem> cartItemOpt = cartItemRepository.findByUserIdAndProductId(userId, productId);
        if (cartItemOpt.isEmpty()) return false;

        cartItemRepository.delete(cartItemOpt.get());

        return true;
    }

    public @Nullable List<CartItem> fetchAllCartItem(String userId) {
        return cartItemRepository.findByUserId(userId);

    }

    @Transactional
    public void clearCart(String userId) {
        cartItemRepository.deleteByUserId(userId);
    }
}
