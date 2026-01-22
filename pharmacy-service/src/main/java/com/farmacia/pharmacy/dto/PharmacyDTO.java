package com.farmacia.pharmacy.dto;

import lombok.*;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PharmacyDTO {
    private UUID id;
    private String name;
    private String address;
    private String neighborhood;
    private String city;
    private String phone;
    private Double latitude;
    private Double longitude;
    private Boolean is24Hours;
    private Double distanceKm;
}
