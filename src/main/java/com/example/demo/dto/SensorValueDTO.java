package com.example.demo.dto;

import java.lang.Double;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SensorValueDTO {

    private String id;
    private String sensorId;
    private Double rawValue;
    private LocalDateTime lastUpdated;

    @Deprecated
    private boolean alert;

    public SensorValueDTO() {}

    public SensorValueDTO(String sensorId, Double rawValue) {
        this.sensorId = sensorId;
        this.rawValue = rawValue;
        this.lastUpdated = LocalDateTime.now();
    }
}
