package com.jugaadly.market.dto;

import java.util.List;

public record CategoryDto(
    Long id,
    String name,
    String description,
    List<SubcategoryDto> subcategories
) {}