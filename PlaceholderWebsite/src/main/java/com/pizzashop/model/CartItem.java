package com.pizzashop.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItem {
    private Long pizzaId;
    private String pizzaName;
    private String imageUrl;
    private OrderItem.Size size;
    private int quantity;
    private BigDecimal unitPrice;
    private String specialInstructions;

    public BigDecimal getTotalPrice() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
