package com.example.gamestore.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long gameId,
        Integer quantity,
        BigDecimal unitPrice
) {
}

