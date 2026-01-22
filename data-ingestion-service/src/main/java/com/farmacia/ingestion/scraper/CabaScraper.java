package com.farmacia.ingestion.scraper;

import com.farmacia.ingestion.model.Pharmacy;
import com.farmacia.ingestion.repository.PharmacyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class CabaScraper {

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(CabaScraper.class);

    private final PharmacyRepository pharmacyRepository;

    public CabaScraper(PharmacyRepository pharmacyRepository) {
        this.pharmacyRepository = pharmacyRepository;
    }

    @Value("${scraper.base-url:https://tufarmaciadeturnohoy.com/capital-federal/}")
    private String baseUrl;

    @Value("${scraper.rate-limit-ms:1000}")
    private int rateLimitMs;

    // Lista de barrios de CABA para scrapear
    private static final List<String> NEIGHBORHOODS = List.of(
        "almagro", "balvanera", "barracas", "belgrano", "boedo",
        "caballito", "colegiales", "constitucion", "devoto", "flores",
        "floresta", "liniers", "lugano", "mataderos", "nunez",
        "palermo", "puerto-madero", "recoleta", "saavedra", 
        "villa-crespo", "villa-del-parque", "villa-luro", "villa-urquiza"
    );

    /**
     * Scrapea todas las farmacias de CABA (todos los barrios)
     */
    public ScraperResult scrapeAll() {
        log.info("🚀 Iniciando scraping de CABA - {} barrios", NEIGHBORHOODS.size());
        
        List<Pharmacy> allPharmacies = new ArrayList<>();
        int successCount = 0;
        int errorCount = 0;

        for (String neighborhood : NEIGHBORHOODS) {
            try {
                List<Pharmacy> pharmacies = scrapeNeighborhood(neighborhood);
                allPharmacies.addAll(pharmacies);
                successCount++;
                log.info("✅ {} - {} farmacias encontradas", neighborhood, pharmacies.size());
                
                // Rate limiting
                Thread.sleep(rateLimitMs);
            } catch (Exception e) {
                errorCount++;
                log.error("❌ Error scrapeando {}: {}", neighborhood, e.getMessage());
            }
        }

        // Guardar en base de datos
        int saved = savePharmacies(allPharmacies);

        log.info("🏁 Scraping completado: {} barrios OK, {} errores, {} farmacias guardadas", 
            successCount, errorCount, saved);

        return new ScraperResult(successCount, errorCount, saved, allPharmacies.size());
    }

    /**
     * Scrapea un barrio específico
     */
    public List<Pharmacy> scrapeNeighborhood(String neighborhood) throws IOException {
        String url = baseUrl + neighborhood + "/";
        log.debug("Scrapeando: {}", url);

        Document doc = Jsoup.connect(url)
            .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .timeout(10000)
            .get();

        List<Pharmacy> pharmacies = new ArrayList<>();

        // Buscar elementos H2 que contienen nombres de farmacias
        Elements headers = doc.select("h2");
        
        for (Element header : headers) {
            String headerText = header.text().trim();
            
            // Ignorar headers que no son farmacias
            if (headerText.contains("¿Qué farmacia") || 
                headerText.contains("Farmacias de turno en") ||
                headerText.isEmpty()) {
                continue;
            }

            // Buscar la lista de datos después del header hasta el próximo header
            Element nextElement = header.nextElementSibling();
            
            while (nextElement != null && !nextElement.tagName().equals("h2")) {
                if (nextElement.tagName().equals("ul")) {
                    log.info("📋 Encontrada lista para: {}", headerText);
                    Pharmacy pharmacy = parsePharmacyFromList(headerText, nextElement, neighborhood, url);
                    if (pharmacy != null) {
                        pharmacies.add(pharmacy);
                        log.info("  ✅ Farmacia parseada: {}", pharmacy.getName());
                    }
                }
                nextElement = nextElement.nextElementSibling();
            }
        }

        return pharmacies;
    }

    /**
     * Parsea una farmacia desde una lista UL
     */
    private Pharmacy parsePharmacyFromList(String name, Element ul, String neighborhood, String sourceUrl) {
        String address = "";
        String phone = "";

        for (Element li : ul.select("li")) {
            String text = li.text().trim();
            
            if (text.startsWith("Farmacia:")) {
                // El nombre ya viene del header, ignorar
                continue;
            } else if (text.startsWith("Dirección:")) {
                address = text.replace("Dirección:", "").trim();
            } else if (text.startsWith("Teléfono:")) {
                phone = extractPhone(text);
            }
        }

        if (address.isEmpty()) {
            return null;
        }

        // Limpiar nombre
        String cleanName = name
            .replace("24 hs.", "")
            .replace("24hs", "")
            .trim();

        // Formatear barrio
        String formattedNeighborhood = formatNeighborhood(neighborhood);

        return Pharmacy.builder()
            .name(cleanName)
            .address(address)
            .neighborhood(formattedNeighborhood)
            .city("CABA")
            .province("Buenos Aires")
            .phone(phone.isEmpty() ? null : phone)
            .is24Hours(name.toLowerCase().contains("24"))
            .sourceUrl(sourceUrl)
            .build();
    }

    /**
     * Extrae número de teléfono
     */
    private String extractPhone(String text) {
        Pattern pattern = Pattern.compile("[\\d\\s\\-\\+]+");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group().trim();
        }
        return "";
    }

    /**
     * Formatea el nombre del barrio
     */
    private String formatNeighborhood(String slug) {
        return switch (slug) {
            case "villa-crespo" -> "Villa Crespo";
            case "villa-del-parque" -> "Villa del Parque";
            case "villa-luro" -> "Villa Luro";
            case "villa-urquiza" -> "Villa Urquiza";
            case "puerto-madero" -> "Puerto Madero";
            default -> {
                String formatted = slug.replace("-", " ");
                yield formatted.substring(0, 1).toUpperCase() + formatted.substring(1);
            }
        };
    }

    /**
     * Guarda las farmacias en la base de datos
     */
    private int savePharmacies(List<Pharmacy> pharmacies) {
        int saved = 0;
        for (Pharmacy pharmacy : pharmacies) {
            try {
                if (!pharmacyRepository.existsByNameAndAddress(pharmacy.getName(), pharmacy.getAddress())) {
                    pharmacyRepository.save(pharmacy);
                    saved++;
                } else {
                    log.debug("Farmacia ya existe: {} - {}", pharmacy.getName(), pharmacy.getAddress());
                }
            } catch (Exception e) {
                log.error("Error guardando farmacia: {}", e.getMessage());
            }
        }
        return saved;
    }

    /**
     * Resultado del scraping
     */
    public record ScraperResult(
        int neighborhoodsScraped,
        int errors,
        int pharmaciesSaved,
        int totalFound
    ) {}
}
