package com.jugaadly.market.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jugaadly.market.entity.Subcategory;

public interface SubcategoryRepository
        extends JpaRepository<Subcategory, Long> {

}