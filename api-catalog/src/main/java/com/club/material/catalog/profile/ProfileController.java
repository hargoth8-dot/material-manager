package com.club.material.catalog.profile;

import com.club.material.catalog.material.Material;
import com.club.material.catalog.material.MaterialRepository;
import com.club.material.catalog.user.User;
import com.club.material.catalog.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final MaterialRepository materialRepository;
    private final UserService userService;

    @GetMapping("/me")
    public ProfileDto getProfile(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        // ⚡ Récupère l’email depuis le SecurityContext
        String email = authentication.getName();
        User user = userService.findByEmailOrThrow(email);

        // ⚡ Charge les 5 derniers matériels de l’utilisateur
        List<Material> lastMaterials = materialRepository
                .findLast5ByOwner(user.getId(), PageRequest.of(0, 5));

        // ⚡ Retourne le DTO
        return new ProfileDto(
                user.getId(),
                user.getEmail(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet()),
                user.getCreatedAt(),
                user.getLastLogin(),
                lastMaterials.stream().map(m -> new ProfileDto.MaterialInfo(
                        m.getId(),
                        m.getName(),
                        m.getType() != null ? m.getType().getName() : "N/A"
                )).toList()
        );
    }
}
