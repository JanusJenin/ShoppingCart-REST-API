package com.example.shoppingcart;

import java.math.BigDecimal;

public record CartItem(Long productId, String productName, BigDecimal price, int quantity, BigDecimal total) {}