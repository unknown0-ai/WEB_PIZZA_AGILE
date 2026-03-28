package com.pizzashop.controller;

import com.pizzashop.dto.OrderDTO;
import com.pizzashop.model.Order;
import com.pizzashop.model.User;
import com.pizzashop.service.CartService;
import com.pizzashop.service.OrderService;
import com.pizzashop.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;
    private final CartService cartService;
    private final UserService userService;

    @GetMapping("/checkout")
    public String checkout(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        var cart = cartService.getCart();
        if (cart.getItems().isEmpty()) {
            return "redirect:/cart";
        }

        OrderDTO orderDTO = new OrderDTO();

        // Pre-fill with user data if logged in
        if (userDetails != null) {
            User user = userService.getUserByEmail(userDetails.getUsername());
            orderDTO.setCustomerName(user.getFullName());
            orderDTO.setCustomerPhone(user.getPhone());
            orderDTO.setCustomerEmail(user.getEmail());
            orderDTO.setDeliveryAddress(user.getAddress());
        }

        model.addAttribute("orderDTO", orderDTO);
        model.addAttribute("cart", cart);
        return "checkout";
    }

    @PostMapping("/place")
    public String placeOrder(@Valid @ModelAttribute OrderDTO orderDTO,
                             BindingResult result,
                             Model model,
                             @AuthenticationPrincipal UserDetails userDetails) {

        if (result.hasErrors()) {
            model.addAttribute("cart", cartService.getCart());
            return "checkout";
        }

        User user = userDetails != null
                ? userService.getUserByEmail(userDetails.getUsername())
                : null;

        Order order = orderService.createOrder(orderDTO, user);
        return "redirect:/order/confirmation/" + order.getOrderNumber();
    }

    @GetMapping("/confirmation/{orderNumber}")
    public String orderConfirmation(@PathVariable String orderNumber, Model model) {
        model.addAttribute("order", orderService.getOrderByNumber(orderNumber));
        return "confirmation";
    }

    @GetMapping("/track/{orderNumber}")
    public String trackOrder(@PathVariable String orderNumber, Model model) {
        model.addAttribute("order", orderService.getOrderByNumber(orderNumber));
        return "order-track";
    }

    @GetMapping("/history")
    public String orderHistory(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        User user = userService.getUserByEmail(userDetails.getUsername());
        model.addAttribute("orders", orderService.getUserOrders(user.getId()));
        return "history";
    }
}
