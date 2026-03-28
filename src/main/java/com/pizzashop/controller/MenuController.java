package com.pizzashop.controller;

import com.pizzashop.service.PizzaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/menu")
@RequiredArgsConstructor
public class MenuController {

    private final PizzaService pizzaService;

    @GetMapping
    public String menu(@RequestParam(required = false) Long category,
                       @RequestParam(required = false) String search,
                       Model model) {

        if (search != null && !search.isBlank()) {
            model.addAttribute("pizzas", pizzaService.searchPizzas(search));
            model.addAttribute("searchTerm", search);
        } else if (category != null) {
            model.addAttribute("pizzas", pizzaService.getPizzasByCategory(category));
            model.addAttribute("selectedCategory", category);
        } else {
            model.addAttribute("pizzas", pizzaService.getAllAvailablePizzas());
        }

        model.addAttribute("categories", pizzaService.getAllCategories());
        return "menu";
    }

    @GetMapping("/{id}")
    public String pizzaDetail(@PathVariable Long id, Model model) {
        model.addAttribute("pizza", pizzaService.getPizzaById(id));
        return "detail";
    }
}
