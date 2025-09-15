package com.smartlogtrack.entrepot.dto.request;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
public class ReceptionColisRequestDTO {
    @NotBlank
    private String reference;

    @NotNull
    private PackageSize size;
}