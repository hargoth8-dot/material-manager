package com.club.material.catalog.material;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    @Query("""
        select m from Material m
        left join m.type t
        left join m.owner o
        where (:typeId is null or t.id = :typeId)
          and (:available is null or m.available = :available)
          and (:ownerId is null or o.id = :ownerId)
          and (
                :storageLoc is null
                or lower(coalesce(m.storageLocation, '')) like lower(concat('%', :storageLoc, '%'))
          )
          and (
                :q is null
                or lower(coalesce(m.name, '')) like lower(concat('%', :q, '%'))
                or lower(coalesce(m.description, '')) like lower(concat('%', :q, '%'))
          )
        """)
    Page<Material> search(@Param("typeId") Long typeId,
                          @Param("available") Boolean available,
                          @Param("storageLoc") String storageLoc,
                          @Param("ownerId") Long ownerId,
                          @Param("q") String q,
                          Pageable pageable);

    // 🔹 Récupère les 5 derniers matériels créés par un user
    @Query("select m from Material m where m.owner.id = :ownerId order by m.createdAt desc")
    List<Material> findLast5ByOwner(@Param("ownerId") Long ownerId, Pageable pageable);
}
