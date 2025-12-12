package com.example.gamestore.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record GameResponse(
        Long id,
        String title,
        String description,
        String genre,
        String platform,
        BigDecimal price,
        Integer stock,
        LocalDate releaseDate,
        Boolean isActive
) {
}

