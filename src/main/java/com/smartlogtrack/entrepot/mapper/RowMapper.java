package com.smartlogtrack.entrepot.mapper;

import com.smartlogtrack.entrepot.dto.request.RowRequest;
import com.smartlogtrack.entrepot.dto.response.RowResponse;
import com.smartlogtrack.entrepot.model.Row;
import org.springframework.stereotype.Component;

@Component
public class RowMapper {

    public Row toEntity(RowRequest request) {
        if (request == null) return null;

        Row row = new Row();
        row.setCode(request.getCode());
        return row;
    }

    public RowResponse toResponse(Row row) {
        if (row == null) return null;

        RowResponse response = new RowResponse();
        response.setId(row.getId());
        response.setCode(row.getCode());
        return response;
    }
}