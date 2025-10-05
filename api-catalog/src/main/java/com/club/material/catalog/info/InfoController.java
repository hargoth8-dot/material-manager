package com.club.material.catalog.info;

import com.club.material.catalog.user.User;
import com.club.material.catalog.user.UserService;
import com.club.material.catalog.security.AppUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/info")
public class InfoController {

    private final UserService userService;

    public InfoController(UserService userService) {
        this.userService = userService;
    }

    // ✅ DTO simplifié pour éviter passwordHash
    public record MeDto(Long id, String email, Set<String> roles) {}

    @GetMapping("/me")
    public MeDto me(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        Object principal = authentication.getPrincipal();
        if (principal instanceof AppUserDetails userDetails) {
            User user = userService.findByIdOrThrow(userDetails.getId());
            return new MeDto(
                    user.getId(),
                    user.getEmail(),
                    user.getRoles().stream()
                            .map(role -> "ROLE_" + role.name()) // 🔹 Ajout du préfixe ROLE_
                            .collect(Collectors.toSet())
            );
        }

        throw new RuntimeException("Utilisateur non authentifié");
    }
}
