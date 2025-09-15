package com.smartlogtrack.entrepot.dto.request;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;

@Data
public class ReceptionColisRequestDTO {
    private String colisId;
    private String reference;
    private PackageSize size;
    private String expediteur;
    private String destinataire;
    private String commentaire;
}