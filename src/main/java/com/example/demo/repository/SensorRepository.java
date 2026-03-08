package com.example.demo.repository;

import com.example.demo.entity.Sensor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorRepository extends JpaRepository<Sensor, UUID> {
    List<Sensor> findAllByUserId(UUID userId);

    @Autowired
    Optional<Sensor> getSensorById(UUID sensorId);
}
