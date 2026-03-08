package com.example.demo.repository;

import com.example.demo.entity.SensorValue;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SensorValueRepository
    extends JpaRepository<SensorValue, UUID>
{
    List<SensorValue> findAllBySensorId(UUID sensorId, Pageable pageable);
}
