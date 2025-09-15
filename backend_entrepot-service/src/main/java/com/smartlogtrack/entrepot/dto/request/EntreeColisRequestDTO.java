package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;

@Data
public class EntreeColisRequestDTO {
    private Long colisId; // ID du colis à stocker
    private String hallName;
    private int floorLevel;
    private String rowCode;
    private String positionCode;
    private String commentaire;
}