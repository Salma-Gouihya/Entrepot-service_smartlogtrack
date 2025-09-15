package com.smartlogtrack.entrepot.dto.request;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class SlotRequest {
    @NotBlank(message = "Le code de position est obligatoire")
    private String positionCode;

    @NotNull(message = "La taille supportée est obligatoire")
    private PackageSize supportedSize;

    @NotNull(message = "L'ID de la rangée est obligatoire")
    private Long rowId;

    @NotNull(message = "L'ID de colis est obligatoire")
    private Long parcelId;

}