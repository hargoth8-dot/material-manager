package com.club.material.catalog.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Vérifie si un email existe déjà (insensible à la casse)
    boolean existsByEmailIgnoreCase(String email);

    // Recherche un utilisateur par email (insensible à la casse)
    Optional<User> findByEmailIgnoreCase(String email);
}
