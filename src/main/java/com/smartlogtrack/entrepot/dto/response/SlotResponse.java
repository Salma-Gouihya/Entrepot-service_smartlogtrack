package com.smartlogtrack.entrepot.dto.response;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Builder;
import lombok.Getter;
import java.util.Optional;

@Getter
@Builder
public final class SlotResponse {
    private final Long id;
    private final String positionCode;
    private final PackageSize supportedSize;
    private final String rowCode;
    private final Integer floorLevel;
    private final String hallName;


    public Optional<String> getRowCode() {
        return Optional.ofNullable(rowCode);
    }

    public Optional<Integer> getFloorLevel() {
        return Optional.ofNullable(floorLevel);
    }

    public Optional<String> getHallName() {
        return Optional.ofNullable(hallName);
    }
}