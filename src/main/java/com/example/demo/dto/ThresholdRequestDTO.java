package com.example.demo.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ThresholdRequestDTO {

    private String sensorId;
    private double thresholdValue;
}
