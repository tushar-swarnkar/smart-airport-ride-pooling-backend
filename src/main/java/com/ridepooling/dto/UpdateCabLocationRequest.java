package com.ridepooling.dto;

import lombok.Data;

@Data
public class UpdateCabLocationRequest {
    private double lat;
    private double lon;
}
