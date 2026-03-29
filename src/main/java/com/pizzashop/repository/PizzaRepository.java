// PizzaRepository.java
package com.pizzashop.repository;

import com.pizzashop.model.Pizza;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface PizzaRepository extends JpaRepository<Pizza, Long> {
    List<Pizza> findByAvailableTrue();
    List<Pizza> findByCategoryId(Long categoryId);
    List<Pizza> findByFeaturedTrueAndAvailableTrue();

    @Query("SELECT p FROM Pizza p WHERE p.available = true AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    List<Pizza> searchPizzas(String keyword);
    List<Pizza> findByNameContainingOrDescriptionContaining(String name, String desc);
    List<Pizza> findByNameContainingOrDescriptionContainingAndCategoryId(String name, String desc, Long categoryId);
    List<Pizza> findByFeaturedTrue();


    List<Pizza> findByPriceSmallBetween(BigDecimal min, BigDecimal max);

}
