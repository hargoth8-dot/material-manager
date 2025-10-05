package com.club.material.catalog.auth;

import com.club.material.catalog.auth.dto.RegisterRequest;
import com.club.material.catalog.security.TokenService;
import com.club.material.catalog.user.User;
import com.club.material.catalog.user.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService users;
    private final TokenService tokens;

    // 🔑 LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String email = body.get("email");
        String password = body.get("password");

        User u;
        try {
            u = users.findByEmailOrThrow(email);
        } catch (Exception e) {
            return ResponseEntity.status(403).body(Map.of("error", "User not found"));
        }

        boolean ok = users.verifyPassword(u, password);
        if (!ok) {
            return ResponseEntity.status(403).body(Map.of("error", "Invalid credentials"));
        }

        String access = tokens.generateAccessToken(u);
        String refresh = tokens.generateRefreshToken(u);

        return ResponseEntity.ok(Map.of(
                "accessToken", access,
                "refreshToken", refresh
        ));
    }

    // 🆕 REGISTER
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        if (users.findByEmail(request.email()).isPresent()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email déjà utilisé"));
        }

        User newUser = users.registerNewUser(request.email(), request.password());

        return ResponseEntity.ok(Map.of(
                "id", newUser.getId(),
                "email", newUser.getEmail(),
                "roles", newUser.getRoles().stream().map(Enum::name).toList()
        ));
    }
}
