package com.example.demo.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.demo.entity.Sensor;
import com.example.demo.repository.SensorRepository;

@Service
public class SensorService {

    private final SensorRepository sensorRepository;

    @Autowired
    public SensorService(SensorRepository sensorRepository) {
        this.sensorRepository = sensorRepository;
    }

    public Sensor SaveSensor(Sensor sensor) {
        try {
            return sensorRepository.save(sensor);
        } catch (Exception e) {
            throw new RuntimeException("Failed to save sensor", e);
        }
    }

    public List<Sensor> getSensorsByUserId(UUID userId) {
        return sensorRepository.findAllByUserId(userId);
    }

    public Optional<Sensor> getSensorById(UUID sensorId) {
        return sensorRepository.getSensorById(sensorId);
    }
}
