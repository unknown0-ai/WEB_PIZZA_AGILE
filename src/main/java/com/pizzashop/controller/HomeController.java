package com.pizzashop.controller;

import com.pizzashop.service.PizzaService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final PizzaService pizzaService;

    @GetMapping("/")
    public String home(Model model, @RequestParam(value = "denied",required = false)boolean rq) {
        model.addAttribute("featuredPizzas", pizzaService.getFeaturedPizzas());
        model.addAttribute("categories", pizzaService.getAllCategories());
        if(rq!=false){
            model.addAttribute("isUser",true);
        }
        return "index.html";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact() {
        return "contact";
    }

    @GetMapping("/access-denied")
    public String accessDenied() { return "access-denied"; }
}
