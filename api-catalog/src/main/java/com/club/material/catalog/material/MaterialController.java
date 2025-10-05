package com.club.material.catalog.material;

import com.club.material.catalog.common.PageResponse;
import com.club.material.catalog.material.dto.CreateMaterialRequest;
import com.club.material.catalog.material.dto.MaterialDto;
import com.club.material.catalog.material.dto.UpdateMaterialRequest;
import com.club.material.catalog.security.AppUserDetails;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
public class MaterialController {

    private final MaterialService service;

    private Long currentUserId(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof AppUserDetails details)) {
            throw new RuntimeException("Utilisateur non authentifié");
        }
        return details.getId();
    }

    private boolean isAdmin(Authentication auth) {
        return auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
    }

    // --- TYPES ---
    @GetMapping("/types")
    public List<MaterialType> listTypes() {
        return service.listTypes();
    }

    @PostMapping(value = "/types", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MaterialType createType(@RequestBody Map<String, String> body) {
        return service.createType(body.get("name"));
    }

    // --- MATERIALS ---
    @GetMapping("/materials")
    public PageResponse<MaterialDto> list(
            @RequestParam(required = false) Long typeId,
            @RequestParam(required = false) Boolean available,
            @RequestParam(required = false, name = "storage") String storageLoc,
            @RequestParam(required = false) Long ownerId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false, defaultValue = "name,asc") String sort
    ) {
        String[] s = sort.split(",");
        Sort.Direction dir = (s.length > 1 && "desc".equalsIgnoreCase(s[1]))
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Pageable pageable = PageRequest.of(page, size, Sort.by(dir, s[0]));
        Page<MaterialDto> p = service.list(typeId, available, storageLoc, ownerId, q, pageable);
        return new PageResponse<>(p.getContent(), p.getNumber(), p.getSize(), p.getTotalElements(), p.getTotalPages());
    }

    @GetMapping("/materials/{id}")
    public MaterialDto get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping(value = "/materials", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MaterialDto create(Authentication auth, @Valid @RequestBody CreateMaterialRequest req) {
        Long userId = currentUserId(auth);
        return service.create(userId, req);
    }

    @PutMapping(value = "/materials/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public MaterialDto update(Authentication auth, @PathVariable Long id, @Valid @RequestBody UpdateMaterialRequest req) {
        return service.update(currentUserId(auth), isAdmin(auth), id, req);
    }

    @DeleteMapping("/materials/{id}")
    public ResponseEntity<Void> delete(Authentication auth, @PathVariable Long id) {
        service.delete(currentUserId(auth), isAdmin(auth), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping(value = "/materials/{id}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MaterialDto upload(Authentication auth, @PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        return service.uploadImage(currentUserId(auth), isAdmin(auth), id, file);
    }
}
