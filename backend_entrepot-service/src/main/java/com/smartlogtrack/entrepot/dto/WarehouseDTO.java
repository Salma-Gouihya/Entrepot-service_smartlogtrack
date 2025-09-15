package com.smartlogtrack.entrepot.dto;

import lombok.Data;

@Data
public class WarehouseDTO {
    private Long id;
    private String name;
    private String location;
    private String status;
    private long totalHalls;
    private long totalFloors;
    private long totalSlots;
}
