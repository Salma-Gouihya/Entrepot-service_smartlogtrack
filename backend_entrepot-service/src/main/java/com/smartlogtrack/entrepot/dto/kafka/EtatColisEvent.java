package com.smartlogtrack.entrepot.dto.kafka;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EtatColisEvent {
    private String colisId;
    private String nouveauStatut; // "RECEPTIONNE" ou "STOCKE"
    private LocalDateTime dateMaj;
    private String source = "entrepot-service";
    private String emplacement;
}