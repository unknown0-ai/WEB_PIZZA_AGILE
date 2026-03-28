package com.pizzashop.service;

import com.pizzashop.dto.CartDTO;
import com.pizzashop.model.CartItem;
import com.pizzashop.model.OrderItem;
import com.pizzashop.model.Pizza;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.context.annotation.SessionScope;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@SessionScope
@RequiredArgsConstructor
public class CartService {

    private final PizzaService pizzaService;
    private List<CartItem> items = new ArrayList<>();

    public void addToCart(Long pizzaId, OrderItem.Size size, int quantity, String instructions) {
        Pizza pizza = pizzaService.getPizzaById(pizzaId);
        BigDecimal price = getPriceBySize(pizza, size);

        // Check if item already exists
        Optional<CartItem> existingItem = items.stream()
                .filter(item -> item.getPizzaId().equals(pizzaId) && item.getSize() == size)
                .findFirst();

        if (existingItem.isPresent()) {
            existingItem.get().setQuantity(existingItem.get().getQuantity() + quantity);
        } else {
            CartItem newItem = new CartItem();
            newItem.setPizzaId(pizzaId);
            newItem.setPizzaName(pizza.getName());
            newItem.setImageUrl(pizza.getImageUrl());
            newItem.setSize(size);
            newItem.setQuantity(quantity);
            newItem.setUnitPrice(price);
            newItem.setSpecialInstructions(instructions);
            items.add(newItem);
        }
    }

    public void updateQuantity(Long pizzaId, OrderItem.Size size, int quantity) {
        items.stream()
                .filter(item -> item.getPizzaId().equals(pizzaId) && item.getSize() == size)
                .findFirst()
                .ifPresent(item -> {
                    if (quantity <= 0) {
                        items.remove(item);
                    } else {
                        item.setQuantity(quantity);
                    }
                });
    }

    public void removeFromCart(Long pizzaId, OrderItem.Size size) {
        items.removeIf(item -> item.getPizzaId().equals(pizzaId) && item.getSize() == size);
    }

    public void clearCart() {
        items.clear();
    }

    public CartDTO getCart() {
        CartDTO cart = new CartDTO();
        cart.setItems(new ArrayList<>(items));
        cart.setSubtotal(calculateSubtotal());
        cart.setDeliveryFee(calculateDeliveryFee());
        cart.setTotal(cart.getSubtotal().add(cart.getDeliveryFee()));
        cart.setItemCount(items.stream().mapToInt(CartItem::getQuantity).sum());
        return cart;
    }

    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    private BigDecimal calculateSubtotal() {
        return items.stream()
                .map(CartItem::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal calculateDeliveryFee() {
        BigDecimal subtotal = calculateSubtotal();
        // Free delivery for orders over 500,000 VND
        return subtotal.compareTo(new BigDecimal("500000")) >= 0
                ? BigDecimal.ZERO
                : new BigDecimal("30000");
    }

    private BigDecimal getPriceBySize(Pizza pizza, OrderItem.Size size) {
        return switch (size) {
            case SMALL -> pizza.getPriceSmall();
            case MEDIUM -> pizza.getPriceMedium();
            case LARGE -> pizza.getPriceLarge();
        };
    }
}
