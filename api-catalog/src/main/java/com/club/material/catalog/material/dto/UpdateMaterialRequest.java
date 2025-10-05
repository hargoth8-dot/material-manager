package com.club.material.catalog.material.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateMaterialRequest(
        @NotBlank String name,
        Long typeId,
        @Min(0) int quantity,
        @Size(max = 2000) String description,
        @Size(max = 255) String storageLocation,
        boolean available
) {}
