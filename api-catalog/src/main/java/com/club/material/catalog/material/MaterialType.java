package com.club.material.catalog.material;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "material_types")
public class MaterialType {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 100, nullable = false, unique = true)
    private String name; // stocké en minuscules

    @Column(name = "created_at", updatable = false, insertable = false)
    private LocalDateTime createdAt;

    // getters/setters
    public Long getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.toLowerCase(); }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
