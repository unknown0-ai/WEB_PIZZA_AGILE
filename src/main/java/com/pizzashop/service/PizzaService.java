package com.pizzashop.service;

import com.pizzashop.model.Pizza;
import com.pizzashop.model.Category;
import com.pizzashop.repository.PizzaRepository;
import com.pizzashop.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PizzaService {

    private final PizzaRepository pizzaRepository;
    private final CategoryRepository categoryRepository;

    public List<Pizza> getAllAvailablePizzas() {
        return pizzaRepository.findByAvailableTrue();
    }

    public List<Pizza> getFeaturedPizzas() {
        return pizzaRepository.findByFeaturedTrueAndAvailableTrue();
    }

    public List<Pizza> getPizzasByCategory(Long categoryId) {
        return pizzaRepository.findByCategoryId(categoryId);
    }

    public Pizza getPizzaById(Long id) {
        return pizzaRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pizza not found: " + id));
    }

    public List<Pizza> searchPizzas(String keyword) {
        return pizzaRepository.searchPizzas(keyword);
    }

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Pizza savePizza(Pizza pizza) {
        return pizzaRepository.save(pizza);
    }

    @Transactional
    public void deletePizza(Long id) {
        pizzaRepository.deleteById(id);
    }
}
