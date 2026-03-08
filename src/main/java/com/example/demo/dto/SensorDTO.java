package com.example.demo.dto;

import com.example.demo.entity.Sensor;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SensorDTO {

    private UUID id;
    private String type;
    private String name;
    private List<SensorValueDTO> values;
    private Double threshold;

    public SensorDTO() {}

    public SensorDTO(Sensor sensor, SensorValueDTO sensorValue) {
        this.id = sensor.getId();
        this.type = sensor.getType();
        this.name = sensor.getName();
        this.values = new ArrayList<>();
        this.values.add(sensorValue);
    }
}
