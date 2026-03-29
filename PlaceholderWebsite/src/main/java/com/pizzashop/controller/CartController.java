package com.pizzashop.controller;

import com.pizzashop.model.OrderItem;
import com.pizzashop.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    @GetMapping
    public String viewCart(Model model) {
        model.addAttribute("cart", cartService.getCart());
        return "cart";
    }

    @PostMapping("/add")
    public String addToCart(@RequestParam Long pizzaId,
                            @RequestParam OrderItem.Size size,
                            @RequestParam(defaultValue = "1") int quantity,
                            @RequestParam(required = false) String instructions,
                            RedirectAttributes redirectAttributes) {
        cartService.addToCart(pizzaId, size, quantity, instructions);
        redirectAttributes.addFlashAttribute("message", "Added to cart!");
        return "redirect:/menu";
    }

    @PostMapping("/update")
    public String updateCart(@RequestParam Long pizzaId,
                             @RequestParam OrderItem.Size size,
                             @RequestParam int quantity) {
        cartService.updateQuantity(pizzaId, size, quantity);
        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long pizzaId,
                                 @RequestParam OrderItem.Size size) {
        cartService.removeFromCart(pizzaId, size);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clearCart() {
        cartService.clearCart();
        return "redirect:/cart";
    }

    // REST endpoint for AJAX updates
    @GetMapping("/count")
    @ResponseBody
    public int getCartCount() {
        if (cartService.getCart() == null) return 0;
        return cartService.getCart().getItemCount();
    }
}
