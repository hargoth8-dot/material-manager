package com.club.material.catalog.profile;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Data
@AllArgsConstructor
public class ProfileDto {
    private Long id;
    private String email;
    private Set<String> roles;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;
    private List<MaterialInfo> lastMaterials;

    @Data
    @AllArgsConstructor
    public static class MaterialInfo {
        private Long id;
        private String name;
        private String type;
    }
}
