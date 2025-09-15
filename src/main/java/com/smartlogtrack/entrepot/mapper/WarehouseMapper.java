package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.WarehouseRequest;
import com.smartlogtrack.entrepot.dto.response.WarehouseResponse;
import com.smartlogtrack.entrepot.model.Warehouse;
import org.springframework.stereotype.Component;

@Component
public class WarehouseMapper {

    public Warehouse toEntity(WarehouseRequest request) {
        if (request == null) return null;

        Warehouse warehouse = new Warehouse();
        warehouse.setName(request.getName());
        return warehouse;
    }

    public WarehouseResponse toResponse(Warehouse warehouse) {
        if (warehouse == null) return null;

        WarehouseResponse response = new WarehouseResponse();
        response.setId(warehouse.getId());
        response.setName(warehouse.getName());
        return response;
    }
}