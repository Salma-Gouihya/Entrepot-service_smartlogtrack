package com.smartlogtrack.entrepot.dto.kafka;

import lombok.Data;

@Data
public class EtatColisEvent {
    private String colisId;
    private String nouveauStatus;
    private String source;
    private String emplacement;
}
