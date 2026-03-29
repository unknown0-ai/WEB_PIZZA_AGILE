// CartDTO.java
package com.pizzashop.dto;

import com.pizzashop.model.CartItem;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class CartDTO {
    private List<CartItem> items;
    private BigDecimal subtotal;
    private BigDecimal deliveryFee;
    private BigDecimal discount;
    private BigDecimal total;
    private int itemCount;
}
