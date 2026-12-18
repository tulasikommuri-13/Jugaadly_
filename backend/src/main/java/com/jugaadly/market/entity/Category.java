package com.jugaadly.market.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
public class Category {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 120)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    private Boolean active = true;

    private Boolean prohibited = false;

    @OneToMany(mappedBy = "category")
    private List<Subcategory> subcategories = new ArrayList<>();
}