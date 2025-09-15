package com.smartlogtrack.entrepot.dto;

import lombok.Data;

@Data
public class SlotDTO {
    private Long id;
    private String positionCode;
    private String supportedSize;
}
