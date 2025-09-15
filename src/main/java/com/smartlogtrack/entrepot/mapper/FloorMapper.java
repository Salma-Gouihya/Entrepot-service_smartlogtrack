package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.FloorRequest;
import com.smartlogtrack.entrepot.dto.response.FloorResponse;
import com.smartlogtrack.entrepot.model.Floor;
import org.springframework.stereotype.Component;

@Component
public class FloorMapper {

    public Floor toEntity(FloorRequest request) {
        if (request == null) return null;

        Floor floor = new Floor();
        floor.setLevel(request.getLevel());
        return floor;
    }

    public FloorResponse toResponse(Floor floor) {
        if (floor == null) return null;

        FloorResponse response = new FloorResponse();
        response.setId(floor.getId());
        response.setLevel(floor.getLevel());
        return response;
    }
}