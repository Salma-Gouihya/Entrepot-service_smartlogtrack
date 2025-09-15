package com.smartlogtrack.entrepot.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ParcelDTO {
    private Long id;
    private String reference;
    private String expediteur;
    private String destinataire;
    private String commentaire;
    private String size;
    private String status;
    private LocalDateTime receivedAt;
    private SlotDTO slot;
}
