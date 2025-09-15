package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;
import javax.validation.constraints.*;

@Data
public class HallRequest {
    @NotBlank(message = "Le nom du hall est obligatoire")
    private String name;

    @NotNull(message = "L'ID de l'entrepôt est obligatoire")
    private Long warehouseId;
}