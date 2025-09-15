package com.smartlogtrack.entrepot.dto.response;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;

import java.util.Optional;

@Data
public class ParcelResponse {
    private Long id;
    private String reference;
    private PackageSize size;
    private String slotPosition; // Ex: "A3" (au lieu de retourner tout l'objet Slot)

    public Optional<String> getOptionalSlotPosition() {
        return Optional.ofNullable(slotPosition);
    }
}