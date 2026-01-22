package com.farmacia.pharmacy.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.locationtech.jts.geom.Point;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "pharmacies")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Pharmacy {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String address;

    private String neighborhood;

    @Column(columnDefinition = "VARCHAR(100) DEFAULT 'CABA'")
    private String city;

    @Column(columnDefinition = "VARCHAR(100) DEFAULT 'Buenos Aires'")
    private String province;

    private String phone;

    @Column(columnDefinition = "geography(Point,4326)")
    private Point location;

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
}
