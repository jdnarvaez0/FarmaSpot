package com.farmacia.pharmacy.controller;

import com.farmacia.pharmacy.dto.PharmacyDTO;
import com.farmacia.pharmacy.service.PharmacyService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/pharmacies")
@RequiredArgsConstructor
@Tag(name = "Pharmacies", description = "API de Farmacias de Turno CABA")
public class PharmacyController {

    private final PharmacyService pharmacyService;

    @GetMapping
    @Operation(summary = "Listar todas las farmacias")
    public ResponseEntity<List<PharmacyDTO>> findAll() {
        return ResponseEntity.ok(pharmacyService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener farmacia por ID")
    public ResponseEntity<PharmacyDTO> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(pharmacyService.findById(id));
    }

    @GetMapping("/neighborhood/{neighborhood}")
    @Operation(summary = "Buscar farmacias por barrio")
    public ResponseEntity<List<PharmacyDTO>> findByNeighborhood(@PathVariable String neighborhood) {
        return ResponseEntity.ok(pharmacyService.findByNeighborhood(neighborhood));
    }

    @GetMapping("/nearby")
    @Operation(summary = "Buscar farmacias cercanas por coordenadas")
    public ResponseEntity<List<PharmacyDTO>> findNearby(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "5") double radiusKm) {
        return ResponseEntity.ok(pharmacyService.findNearby(lat, lon, radiusKm));
    }

    @GetMapping("/search")
    @Operation(summary = "Buscar farmacias por nombre")
    public ResponseEntity<List<PharmacyDTO>> search(@RequestParam String q) {
        return ResponseEntity.ok(pharmacyService.search(q));
    }

    @GetMapping("/neighborhoods")
    @Operation(summary = "Listar todos los barrios disponibles")
    public ResponseEntity<List<String>> getNeighborhoods() {
        return ResponseEntity.ok(pharmacyService.getNeighborhoods());
    }
}
