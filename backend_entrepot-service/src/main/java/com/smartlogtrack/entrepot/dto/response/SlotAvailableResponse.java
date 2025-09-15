package com.smartlogtrack.entrepot.dto.response;

import com.smartlogtrack.entrepot.model.PackageSize;
import lombok.Data;

@Data
public class SlotAvailableResponse {
    private Long id;
    private String positionCode;
    private PackageSize supportedSize;
    private String hallName;
    private int floorLevel;
    private String rowCode;
    private String warehouseName;
    
    public SlotAvailableResponse() {
        // Constructeur par défaut requis
    }
    
    public SlotAvailableResponse(Long id, String positionCode, PackageSize supportedSize, 
                               String hallName, int floorLevel, String rowCode, String warehouseName) {
        this.id = id;
        this.positionCode = positionCode;
        this.supportedSize = supportedSize;
        this.hallName = hallName;
        this.floorLevel = floorLevel;
        this.rowCode = rowCode;
        this.warehouseName = warehouseName;
    }
}
