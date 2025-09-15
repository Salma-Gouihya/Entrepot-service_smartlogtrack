package com.smartlogtrack.entrepot.dto.request;

import com.smartlogtrack.entrepot.model.PackageSize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ParcelReceptionRequest {
    
    @NotBlank(message = "La référence du colis est obligatoire")
    private String reference;
    
    @NotNull(message = "La taille du colis est obligatoire")
    private PackageSize size;
    
    // slotId supprimé - assignation automatique selon la taille
    
    @NotBlank(message = "Le destinataire est obligatoire")
    private String destinataire;
    
    @NotBlank(message = "L'expéditeur est obligatoire")
    private String expediteur;
    
    private String commentaire;
}
