package com.example.demo.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.lang.Double;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class SensorValue {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "sensor_id")
    private Sensor sensor;

    // @ManyToOne
    // private Sensor sensor;
    @Column(nullable = false)
    private Double rawValue;

    private LocalDateTime lastUpdated = LocalDateTime.now();

    public SensorValue() {}

    public SensorValue(UUID id, Double rawValue) {
        this.id = id;
        this.rawValue = rawValue;
        this.lastUpdated = LocalDateTime.now();
    }
}
