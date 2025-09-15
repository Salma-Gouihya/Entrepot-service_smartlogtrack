package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class RowRequest {
    @NotBlank(message = "Le code de la rangée est obligatoire")
    private String code;

    @NotNull(message = "L'ID de l'étage est obligatoire")
    private Long floorId;
}