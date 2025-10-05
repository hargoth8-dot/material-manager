package com.club.material.catalog.material.dto;

import com.club.material.catalog.material.Material;

public record MaterialDto(
        Long id,
        Long ownerId,
        String name,
        Long typeId,
        String typeName,
        int quantity,
        String description,
        String imageUrl,
        String storageLocation,
        boolean available
) {
    public static MaterialDto from(Material m) {
        return new MaterialDto(
                m.getId(),
                m.getOwner() != null ? m.getOwner().getId() : null,
                m.getName(),
                m.getType() != null ? m.getType().getId() : null,
                m.getType() != null ? m.getType().getName() : null, // ✅ safe access
                m.getQuantity(),
                m.getDescription(),
                m.getImageUrl(),
                m.getStorageLocation(),
                m.isAvailable()
        );
    }
}
