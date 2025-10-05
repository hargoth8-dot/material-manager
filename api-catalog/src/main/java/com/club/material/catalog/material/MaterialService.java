package com.club.material.catalog.material;

import com.club.material.catalog.material.dto.CreateMaterialRequest;
import com.club.material.catalog.material.dto.MaterialDto;
import com.club.material.catalog.material.dto.UpdateMaterialRequest;
import com.club.material.catalog.user.User; // adapte si ton package diffère
import com.club.material.catalog.user.UserService; // déjà présent dans ton projet selon tes mémos
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MaterialService {

    private final MaterialRepository repository;
    private final MaterialTypeRepository typeRepository;
    private final UserService userService;

    @Value("${app.uploads.dir:/app/uploads}")
    private String uploadsDir;

    // --- TYPES ---
    public List<MaterialType> listTypes() {
        return typeRepository.findAll();
    }

    @Transactional
    public MaterialType createType(String name) {
        MaterialType type = new MaterialType();
        type.setName(name);
        return typeRepository.save(type);
    }

    // --- MATERIALS ---
    public Page<MaterialDto> list(Long typeId, Boolean available, String storageLoc,
                                  Long ownerId, String q, Pageable pageable) {
        Page<Material> page = repository.search(typeId, available, storageLoc, ownerId, q, pageable);
        return page.map(MaterialDto::from);
    }

    public MaterialDto get(Long id) {
        Material material = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));
        return MaterialDto.from(material);
    }

    @Transactional
    public MaterialDto create(Long userId, CreateMaterialRequest req) {
        User owner = userService.findByIdOrThrow(userId); // déjà dispo selon tes notes
        MaterialType type = null;
        if (req.typeId() != null) {
            type = typeRepository.findById(req.typeId())
                    .orElseThrow(() -> new RuntimeException("Type introuvable: " + req.typeId()));
        }

        Material m = new Material();
        m.setOwner(owner);
        m.setType(type);
        m.setName(req.name());
        m.setDescription(req.description());
        m.setQuantity(req.quantity());
        m.setAvailable(req.available());
        m.setStorageLocation(req.storageLocation());

        return MaterialDto.from(repository.save(m));
    }

    @Transactional
    public MaterialDto update(Long userId, boolean isAdmin, Long id, UpdateMaterialRequest req) {
        Material m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

        if (!isAdmin && (m.getOwner() == null || !m.getOwner().getId().equals(userId))) {
            throw new RuntimeException("Vous n’avez pas la permission de modifier ce matériel");
        }

        if (req.typeId() != null) {
            MaterialType type = typeRepository.findById(req.typeId())
                    .orElseThrow(() -> new RuntimeException("Type introuvable: " + req.typeId()));
            m.setType(type);
        } else {
            m.setType(null);
        }

        m.setName(req.name());
        m.setDescription(req.description());
        m.setQuantity(req.quantity());
        m.setAvailable(req.available());
        m.setStorageLocation(req.storageLocation());

        return MaterialDto.from(repository.save(m));
    }

    @Transactional
    public void delete(Long userId, boolean isAdmin, Long id) {
        Material m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

        if (!isAdmin && (m.getOwner() == null || !m.getOwner().getId().equals(userId))) {
            throw new RuntimeException("Vous n’avez pas la permission de supprimer ce matériel");
        }

        repository.delete(m);
    }

    @Transactional
    public MaterialDto uploadImage(Long userId, boolean isAdmin, Long id, MultipartFile file) throws IOException {
        Material m = repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Matériel introuvable"));

        if (!isAdmin && (m.getOwner() == null || !m.getOwner().getId().equals(userId))) {
            throw new RuntimeException("Vous n’avez pas la permission de modifier l’image de ce matériel");
        }

        // Chemin uploads (configurable via app.uploads.dir)
        Path base = Paths.get(uploadsDir).toAbsolutePath().normalize();
        Files.createDirectories(base);

        String safeOriginal = file.getOriginalFilename() == null ? "file" : file.getOriginalFilename().replaceAll("[\\s]+", "_");
        String fileName = "material_" + id + "_" + safeOriginal;
        Path target = base.resolve(fileName).normalize();

        file.transferTo(target.toFile());

        // URL à stocker (ex: /uploads/filename) – adapte selon comment tu serres les fichiers statiques
        String publicUrl = "/uploads/" + fileName;
        m.setImageUrl(publicUrl);

        return MaterialDto.from(repository.save(m));
    }
}
