package com.smartlogtrack.entrepot.dto.response;

import com.smartlogtrack.entrepot.model.PackageSize;
import com.smartlogtrack.entrepot.model.ParcelStatus;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Optional;

@Data
public class ParcelResponse {
    private Long id;
    private String reference;
    private PackageSize size;
    private ParcelStatus status;
    private String expediteur;
    private String destinataire;
    private String commentaire;
    private LocalDateTime receivedAt;
    private String slotPosition; // Ex: "A3" (au lieu de retourner tout l'objet Slot)

    public Optional<String> getOptionalSlotPosition() {
        return Optional.ofNullable(slotPosition);
    }
}