package com.smartlogtrack.entrepot.dto.request;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class ParcelRequest {
    @NotBlank(message = "La référence est obligatoire")
    private String reference;

    @NotNull(message = "La taille est obligatoire")
    private PackageSize size;

    private Long slotId; // Optionnel (pour associer le colis à un emplacement)
}