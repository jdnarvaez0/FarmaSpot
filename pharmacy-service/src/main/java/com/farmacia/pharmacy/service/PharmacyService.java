package com.farmacia.pharmacy.service;

import com.farmacia.pharmacy.dto.PharmacyDTO;
import com.farmacia.pharmacy.entity.Pharmacy;
import com.farmacia.pharmacy.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PharmacyService {

    private final PharmacyRepository pharmacyRepository;

    public List<PharmacyDTO> findAll() {
        return pharmacyRepository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    public PharmacyDTO findById(UUID id) {
        return pharmacyRepository.findById(id)
                .map(this::toDTO)
                .orElseThrow(() -> new RuntimeException("Pharmacy not found: " + id));
    }

    public List<PharmacyDTO> findByNeighborhood(String neighborhood) {
        return pharmacyRepository.findByNeighborhoodIgnoreCase(neighborhood).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<PharmacyDTO> findNearby(double latitude, double longitude, double radiusKm) {
        double radiusMeters = radiusKm * 1000;
        return pharmacyRepository.findNearby(latitude, longitude, radiusMeters).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<PharmacyDTO> search(String query) {
        return pharmacyRepository.findByNameContainingIgnoreCase(query).stream()
                .map(this::toDTO)
                .toList();
    }

    public List<String> getNeighborhoods() {
        return pharmacyRepository.findAllNeighborhoods();
    }

    private PharmacyDTO toDTO(Pharmacy pharmacy) {
        Double lat = null;
        Double lon = null;

        if (pharmacy.getLocation() != null) {
            lat = pharmacy.getLocation().getY();
            lon = pharmacy.getLocation().getX();
        }

        return PharmacyDTO.builder()
                .id(pharmacy.getId())
                .name(pharmacy.getName())
                .address(pharmacy.getAddress())
                .neighborhood(pharmacy.getNeighborhood())
                .city(pharmacy.getCity())
                .phone(pharmacy.getPhone())
                .latitude(lat)
                .longitude(lon)
                .is24Hours(pharmacy.getIs24Hours())
                .build();
    }
}
