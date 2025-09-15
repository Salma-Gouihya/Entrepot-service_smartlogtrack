package com.smartlogtrack.entrepot.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class WarehouseRecommendationResponse {
    private Long warehouseId;
    private String warehouseName;
    private int availableSlots;
    private double efficiency;
    private int score;
    private String reason;
    private boolean isRecommended;
    private String warning; // Avertissement si choix sous-optimal
}
