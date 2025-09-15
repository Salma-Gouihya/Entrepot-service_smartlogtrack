package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
public class WarehouseRequest {
    @NotBlank(message = "Le nom de l'entrepôt est obligatoire")
    private String name;
}