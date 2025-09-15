package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.HallRequest;
import com.smartlogtrack.entrepot.dto.response.HallResponse;
import com.smartlogtrack.entrepot.model.Hall;
import org.springframework.stereotype.Component;

@Component
public class HallMapper {

    public Hall toEntity(HallRequest request) {
        if (request == null) return null;

        Hall hall = new Hall();
        hall.setName(request.getName());
        return hall;
    }

    public HallResponse toResponse(Hall hall) {
        if (hall == null) return null;

        HallResponse response = new HallResponse();
        response.setId(hall.getId());
        response.setName(hall.getName());
        return response;
    }
}