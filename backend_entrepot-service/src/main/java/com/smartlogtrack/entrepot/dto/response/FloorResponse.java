package com.smartlogtrack.entrepot.dto.response;

import lombok.Data;

import java.util.Optional;

@Data
public class FloorResponse {
    private Long id;
    private Integer level;
    private String hallName;

    public Optional<String> getOptionalHallName() {
        return Optional.ofNullable(hallName);
    }
}