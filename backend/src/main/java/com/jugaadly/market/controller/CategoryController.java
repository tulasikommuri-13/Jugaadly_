package com.jugaadly.market.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;
import org.springframework.transaction.annotation.Transactional;

import com.jugaadly.market.entity.Subcategory;
import com.jugaadly.market.repository.CategoryRepository;
import com.jugaadly.market.dto.CategoryDto;
import com.jugaadly.market.dto.SubcategoryDto;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository repo;

    @GetMapping
    @Transactional(readOnly = true)
    public List<CategoryDto> all() {

        return repo.findAllActiveWithSubcategories()
                .stream()
                .map(c -> new CategoryDto(
                        c.getId(),
                        c.getName(),
                        c.getDescription(),
                        c.getSubcategories()
                                .stream()
                                .filter(Subcategory::getActive)
                                .map(s -> new SubcategoryDto(
                                        s.getId(),
                                        s.getName()))
                                .toList()
                ))
                .toList();
    }
}