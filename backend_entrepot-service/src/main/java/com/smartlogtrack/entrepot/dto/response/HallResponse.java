package com.smartlogtrack.entrepot.dto.response;

import lombok.Data;

import java.util.Optional;

@Data
public class HallResponse {
    private Long id;
    private String name;
    private String warehouseName;

    public Optional<String> getOptionalWarehouseName() {
        return Optional.ofNullable(warehouseName);
    }
}