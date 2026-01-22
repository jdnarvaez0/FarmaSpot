package com.farmacia.ingestion.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pharmacies")
public class Pharmacy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String neighborhood;

    private String city = "CABA";

    private String province = "Buenos Aires";

    private String phone;

    private Double latitude;
    private Double longitude;

    @Column(name = "is_24_hours")
    private Boolean is24Hours;

    @Column(name = "source_url")
    private String sourceUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    public Pharmacy() {}

    public Pharmacy(UUID id, String name, String address, String neighborhood, String city, String province, String phone, Double latitude, Double longitude, Boolean is24Hours, String sourceUrl, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.name = name;
        this.address = address;
        this.neighborhood = neighborhood;
        this.city = city;
        this.province = province;
        this.phone = phone;
        this.latitude = latitude;
        this.longitude = longitude;
        this.is24Hours = is24Hours;
        this.sourceUrl = sourceUrl;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public static PharmacyBuilder builder() {
        return new PharmacyBuilder();
    }

    public static class PharmacyBuilder {
        private UUID id;
        private String name;
        private String address;
        private String neighborhood;
        private String city = "CABA";
        private String province = "Buenos Aires";
        private String phone;
        private Double latitude;
        private Double longitude;
        private Boolean is24Hours;
        private String sourceUrl;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;

        PharmacyBuilder() {}

        public PharmacyBuilder id(UUID id) { this.id = id; return this; }
        public PharmacyBuilder name(String name) { this.name = name; return this; }
        public PharmacyBuilder address(String address) { this.address = address; return this; }
        public PharmacyBuilder neighborhood(String neighborhood) { this.neighborhood = neighborhood; return this; }
        public PharmacyBuilder city(String city) { this.city = city; return this; }
        public PharmacyBuilder province(String province) { this.province = province; return this; }
        public PharmacyBuilder phone(String phone) { this.phone = phone; return this; }
        public PharmacyBuilder latitude(Double latitude) { this.latitude = latitude; return this; }
        public PharmacyBuilder longitude(Double longitude) { this.longitude = longitude; return this; }
        public PharmacyBuilder is24Hours(Boolean is24Hours) { this.is24Hours = is24Hours; return this; }
        public PharmacyBuilder sourceUrl(String sourceUrl) { this.sourceUrl = sourceUrl; return this; }
        
        public Pharmacy build() {
            return new Pharmacy(id, name, address, neighborhood, city, province, phone, latitude, longitude, is24Hours, sourceUrl, createdAt, updatedAt);
        }
    }

    // Getters
    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public String getNeighborhood() { return neighborhood; }
    public String getCity() { return city; }
    public String getProvince() { return province; }
    public String getPhone() { return phone; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public Boolean getIs24Hours() { return is24Hours; }
    public String getSourceUrl() { return sourceUrl; }
    
    // Setters
    public void setName(String name) { this.name = name; }
    public void setAddress(String address) { this.address = address; }
    public void setNeighborhood(String neighborhood) { this.neighborhood = neighborhood; }
}
