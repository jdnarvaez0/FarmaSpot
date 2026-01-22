package com.farmacia.pharmacy.repository;

import com.farmacia.pharmacy.entity.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface PharmacyRepository extends JpaRepository<Pharmacy, UUID> {

    List<Pharmacy> findByNeighborhoodIgnoreCase(String neighborhood);

    List<Pharmacy> findByNameContainingIgnoreCase(String name);

    @Query(value = """
            SELECT * FROM pharmacies p
            WHERE ST_DWithin(
                p.location::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography,
                :radiusMeters
            )
            ORDER BY ST_Distance(
                p.location::geography,
                ST_SetSRID(ST_MakePoint(:longitude, :latitude), 4326)::geography
            )
            """, nativeQuery = true)
    List<Pharmacy> findNearby(
            @Param("latitude") double latitude,
            @Param("longitude") double longitude,
            @Param("radiusMeters") double radiusMeters);

    @Query("SELECT DISTINCT p.neighborhood FROM Pharmacy p WHERE p.neighborhood IS NOT NULL ORDER BY p.neighborhood")
    List<String> findAllNeighborhoods();
}
