package com.smartlogtrack.entrepot.dto.response;

import lombok.Data;
import java.util.List;
import java.util.Optional;

@Data
public class WarehouseResponse {
    private Long id;
    private String name;
    private List<String> hallNames; // Noms des halls (simplifié)

    public Optional<List<String>> getOptionalHallNames() {
        return Optional.ofNullable(hallNames);
    }

}