package com.club.material.catalog.material;

import org.springframework.data.jpa.domain.Specification;

public class MaterialSpecifications {
    public static Specification<Material> hasTypeId(Long typeId) {
        return (root, query, cb) ->
                typeId == null ? cb.conjunction() : cb.equal(root.get("type").get("id"), typeId);
    }
    public static Specification<Material> hasAvailable(Boolean available) {
        return (root, query, cb) ->
                available == null ? cb.conjunction() : cb.equal(root.get("available"), available);
    }
    public static Specification<Material> hasOwnerId(Long ownerId) {
        return (root, query, cb) ->
                ownerId == null ? cb.conjunction() : cb.equal(root.get("owner").get("id"), ownerId);
    }
    public static Specification<Material> hasStorage(String storage) {
        return (root, query, cb) ->
                (storage == null || storage.isBlank()) ? cb.conjunction()
                        : cb.like(cb.lower(root.get("storageLocation")), "%" + storage.toLowerCase() + "%");
    }
    public static Specification<Material> fullText(String q) {
        return (root, query, cb) -> {
            if (q == null || q.isBlank()) return cb.conjunction();
            String like = "%" + q.toLowerCase() + "%";
            return cb.or(
                cb.like(cb.lower(root.get("name")), like),
                cb.like(cb.lower(root.get("description")), like),
                cb.like(cb.lower(root.get("storageLocation")), like)
            );
        };
    }
}
