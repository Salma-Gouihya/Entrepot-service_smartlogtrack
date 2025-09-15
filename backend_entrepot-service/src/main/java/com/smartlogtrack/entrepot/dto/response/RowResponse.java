package com.smartlogtrack.entrepot.dto.response;

import lombok.Data;

import java.util.Optional;

@Data
public class RowResponse {
    private Long id;
    private String code;
    private Integer floorLevel;

    public Optional<Integer> getOptionalFloorLevel() {
        return Optional.ofNullable(floorLevel);
    }
}