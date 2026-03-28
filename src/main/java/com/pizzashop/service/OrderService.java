package com.pizzashop.service;

import com.pizzashop.dto.OrderDTO;
import com.pizzashop.model.*;
import com.pizzashop.repository.OrderRepository;
import com.pizzashop.repository.PizzaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final PizzaRepository pizzaRepository;
    private final CartService cartService;

    @Transactional
    public Order createOrder(OrderDTO orderDTO, User user) {
        Order order = new Order();
        order.setOrderNumber(generateOrderNumber());
        order.setUser(user);
        order.setCustomerName(orderDTO.getCustomerName());
        order.setCustomerPhone(orderDTO.getCustomerPhone());
        order.setCustomerEmail(orderDTO.getCustomerEmail());
        order.setDeliveryAddress(orderDTO.getDeliveryAddress());
        order.setPaymentMethod(orderDTO.getPaymentMethod());
        order.setNotes(orderDTO.getNotes());

        // Add items from cart
        for (CartItem cartItem : cartService.getItems()) {
            Pizza pizza = pizzaRepository.findById(cartItem.getPizzaId())
                    .orElseThrow(() -> new RuntimeException("Pizza not found"));

            OrderItem orderItem = new OrderItem();
            orderItem.setPizza(pizza);
            orderItem.setSize(cartItem.getSize());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getUnitPrice());
            orderItem.setTotalPrice(cartItem.getTotalPrice());
            orderItem.setSpecialInstructions(cartItem.getSpecialInstructions());

            order.addItem(orderItem);
        }

        // Calculate totals
        var cart = cartService.getCart();
        order.setSubtotal(cart.getSubtotal());
        order.setDeliveryFee(cart.getDeliveryFee());
        order.setTotal(cart.getTotal());

        Order savedOrder = orderRepository.save(order);
        cartService.clearCart();

        return savedOrder;
    }

    public Order getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderNumber));
    }

    public List<Order> getUserOrders(Long userId) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Order> getOrdersByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    @Transactional
    public Order updateOrderStatus(Long orderId, Order.OrderStatus status) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status);
        order.setUpdatedAt(LocalDateTime.now());
        return orderRepository.save(order);
    }

    private String generateOrderNumber() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String uuid = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "ORD-" + timestamp + "-" + uuid;
    }
}
