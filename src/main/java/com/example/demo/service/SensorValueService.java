package com.example.demo.service;

import com.example.demo.entity.SensorValue;
import com.example.demo.repository.SensorValueRepository;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

@Service
public class SensorValueService {

    private final SensorValueRepository sensorValueRepository;

    @Autowired
    public SensorValueService(SensorValueRepository sensorValueRepository) {
        this.sensorValueRepository = sensorValueRepository;
    }

    public SensorValue saveSensorValue(SensorValue sensorValue) {
        try {
            return sensorValueRepository.save(sensorValue);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save sensor value", e);
        }
    }

    public List<SensorValue> getAllSensorValues(UUID sensorId, Integer limit) {
        /*
         * Page limit for sensors data limit
         */
        Pageable limitable = PageRequest.of(
            0,
            limit != null ? limit : 300,
            Sort.by(Sort.Direction.DESC, "lastUpdated")
        );

        return sensorValueRepository.findAllBySensorId(sensorId, limitable);
    }
}
