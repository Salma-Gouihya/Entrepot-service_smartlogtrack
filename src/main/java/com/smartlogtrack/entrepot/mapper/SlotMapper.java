package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.SlotRequest;
import com.smartlogtrack.entrepot.dto.response.SlotResponse;
import com.smartlogtrack.entrepot.model.Slot;
import com.smartlogtrack.entrepot.model.PackageSize;
import org.springframework.stereotype.Component;

@Component
public class SlotMapper {

    public Slot toEntity(SlotRequest request) {
        if (request == null) return null;

        Slot slot = new Slot();
        slot.setPositionCode(request.getPositionCode());
        slot.setSupportedSize(request.getSupportedSize());
        return slot;
    }

    public SlotResponse toResponse(Slot slot) {
        if (slot == null) return null;

        // Construction manuelle de SlotResponse avec son builder Lombok
        return SlotResponse.builder()
                .id(slot.getId())
                .positionCode(slot.getPositionCode())
                .rowCode(slot.getRow() != null ? slot.getRow().getCode() : null)
                .floorLevel(slot.getRow() != null && slot.getRow().getFloor() != null ?
                        slot.getRow().getFloor().getLevel() : 0)
                .hallName(slot.getRow() != null && slot.getRow().getFloor() != null &&
                        slot.getRow().getFloor().getHall() != null ?
                        slot.getRow().getFloor().getHall().getName() : null)
                .supportedSize(slot.getSupportedSize())
                .build();
    }
}