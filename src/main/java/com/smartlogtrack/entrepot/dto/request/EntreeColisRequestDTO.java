package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
public class EntreeColisRequestDTO {
    @NotNull
    @Min(1)
    private Long colisId;//ID du colis à stocker

    @NotNull
    @Min(1)
    private Long slotId; // ID de l'emplacement (slot)
    private String hallName;
    private int floorLevel;
    private String rowCode;
    private String positionCode; private String commentaire;
}