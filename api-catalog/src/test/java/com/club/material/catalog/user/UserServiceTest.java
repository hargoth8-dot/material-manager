package com.club.material.catalog.user;

import com.club.material.catalog.material.Material;
import com.club.material.catalog.material.MaterialRepository;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class UserServiceTest {

    @Test
    void testFindLast5ByOwner() {
        // ARRANGE
        Long userId = 1L;
        MaterialRepository materialRepository = mock(MaterialRepository.class);

        // Création de 2 faux matériels (pas besoin d'id car géré par la DB)
        Material mat1 = new Material();
        mat1.setName("Table de jeu");

        Material mat2 = new Material();
        mat2.setName("Décor montagne");

        List<Material> fakeMaterials = List.of(mat1, mat2);

        // On mock la méthode findLast5ByOwner (avec Pageable)
        when(materialRepository.findLast5ByOwner(eq(userId), any(PageRequest.class)))
                .thenReturn(fakeMaterials);

        // ACT
        List<Material> results = materialRepository.findLast5ByOwner(userId, PageRequest.of(0, 5));

        // ASSERT
        assertThat(results).hasSize(2);
        assertThat(results.get(0).getName()).isEqualTo("Table de jeu");

        // Vérifie que la méthode a bien été appelée
        verify(materialRepository, times(1))
                .findLast5ByOwner(eq(userId), any(PageRequest.class));
    }
}
