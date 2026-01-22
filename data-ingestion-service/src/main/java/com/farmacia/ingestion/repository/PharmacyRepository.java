package com.farmacia.ingestion.repository;

import com.farmacia.ingestion.model.Pharmacy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface PharmacyRepository extends JpaRepository<Pharmacy, UUID> {
    
    Optional<Pharmacy> findByNameAndAddress(String name, String address);
    
    boolean existsByNameAndAddress(String name, String address);
}
