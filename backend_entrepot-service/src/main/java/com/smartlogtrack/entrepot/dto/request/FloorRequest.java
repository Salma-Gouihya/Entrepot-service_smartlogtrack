package com.smartlogtrack.entrepot.dto.request;

import lombok.Data;
import jakarta.validation.constraints.*;

@Data
public class FloorRequest {
    @NotNull(message = "Le niveau est obligatoire")
    private Integer level;

    @NotNull(message = "L'ID du hall est obligatoire")
    private Long hallId;
}