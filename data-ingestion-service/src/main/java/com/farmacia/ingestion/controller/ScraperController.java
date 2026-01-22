package com.farmacia.ingestion.controller;

import com.farmacia.ingestion.model.Pharmacy;
import com.farmacia.ingestion.repository.PharmacyRepository;
import com.farmacia.ingestion.scraper.CabaScraper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ingestion")
public class ScraperController {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(ScraperController.class);

    private final CabaScraper cabaScraper;
    private final PharmacyRepository pharmacyRepository;

    public ScraperController(CabaScraper cabaScraper, PharmacyRepository pharmacyRepository) {
        this.cabaScraper = cabaScraper;
        this.pharmacyRepository = pharmacyRepository;
    }

    /**
     * Ejecuta el scraping de todos los barrios de CABA
     */
    @PostMapping("/scrape/caba")
    public ResponseEntity<CabaScraper.ScraperResult> scrapeCaba() {
        log.info("📥 Solicitud de scraping CABA recibida");
        CabaScraper.ScraperResult result = cabaScraper.scrapeAll();
        return ResponseEntity.ok(result);
    }

    /**
     * Scrapea un barrio específico
     */
    @PostMapping("/scrape/caba/{neighborhood}")
    public ResponseEntity<?> scrapeNeighborhood(@PathVariable String neighborhood) {
        try {
            log.info("📥 Scrapeando barrio: {}", neighborhood);
            List<Pharmacy> pharmacies = cabaScraper.scrapeNeighborhood(neighborhood);
            return ResponseEntity.ok(Map.of(
                "neighborhood", neighborhood,
                "pharmaciesFound", pharmacies.size(),
                "pharmacies", pharmacies
            ));
        } catch (Exception e) {
            log.error("Error scrapeando {}: {}", neighborhood, e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                "error", e.getMessage(),
                "neighborhood", neighborhood
            ));
        }
    }

    /**
     * Obtiene estadísticas actuales
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getStats() {
        long totalPharmacies = pharmacyRepository.count();
        List<Object[]> byNeighborhood = pharmacyRepository.findAll().stream()
            .collect(java.util.stream.Collectors.groupingBy(
                Pharmacy::getNeighborhood,
                java.util.stream.Collectors.counting()
            ))
            .entrySet().stream()
            .map(e -> new Object[]{e.getKey(), e.getValue()})
            .toList();

        return ResponseEntity.ok(Map.of(
            "totalPharmacies", totalPharmacies,
            "byNeighborhood", byNeighborhood
        ));
    }

    /**
     * Lista todas las farmacias guardadas
     */
    @GetMapping("/pharmacies")
    public ResponseEntity<List<Pharmacy>> getAllPharmacies() {
        return ResponseEntity.ok(pharmacyRepository.findAll());
    }

    /**
     * Health check
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
            "status", "UP",
            "service", "data-ingestion-service"
        ));
    }
}
