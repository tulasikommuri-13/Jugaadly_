package com.jugaadly.market.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.jugaadly.market.entity.Category;

public interface CategoryRepository
        extends JpaRepository<Category, Long> {

    @Query("select distinct c from Category c " +
           "left join fetch c.subcategories " +
           "where c.active = true and c.prohibited = false " +
           "order by c.name")
    List<Category> findAllActiveWithSubcategories();
}