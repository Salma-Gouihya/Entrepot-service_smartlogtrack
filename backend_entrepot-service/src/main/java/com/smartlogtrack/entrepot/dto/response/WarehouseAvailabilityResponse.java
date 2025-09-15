package com.smartlogtrack.entrepot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseAvailabilityResponse {
    private Long id;
    private String name;
    private String location;
    private int totalSlots;
    private int availableSlots;
    private int occupiedSlots;
    private double fillRate;
    private String status; // AVAILABLE, BUSY, FULL, CRITICAL
    private boolean canAcceptSize; // Peut accepter la taille de colis demandée
}
