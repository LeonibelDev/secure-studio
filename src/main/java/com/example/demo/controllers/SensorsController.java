package com.example.demo.controllers;

import com.example.demo.dto.SensorDTO;
import com.example.demo.dto.SensorRequest;
import com.example.demo.dto.SensorValueDTO;
import com.example.demo.dto.ThresholdRequestDTO;
import com.example.demo.entity.Sensor;
import com.example.demo.entity.SensorValue;
import com.example.demo.entity.User;
import com.example.demo.service.SensorService;
import com.example.demo.service.SensorValueService;
import com.example.demo.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/sensors")
public class SensorsController {

    private final SensorService sensorService;
    private final UserService userService;
    private final SensorValueService sensorValueService;
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    public SensorsController(
        SensorService sensorService,
        UserService userService,
        SensorValueService sensorValueService,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.sensorService = sensorService;
        this.userService = userService;
        this.sensorValueService = sensorValueService;
        this.messagingTemplate = messagingTemplate;
    }

    /*
    *   Get all sensors and their values for the authenticated user
     *  The endpoint should return a list of sensors with their corresponding values.
     *  Each sensor should include its type, name, and a list of its values (raw value and last updated timestamp).
     *  [
       {
         "id": "6cbea991-e442-4eaf-86a2-5e4d098149b2",
         "type": "temprature",
         "name": "main office",
         "values": [
           {
             "id": "56365953-1923-44df-8455-a2bd76798439",
             "sensorId": "6cbea991-e442-4eaf-86a2-5e4d098149b2",
             "rawValue": 27.2,
             "lastUpdated": "2026-02-21T22:56:48.942808"
           }
         ],
         "threshold": 0
       }
     ]
    */
    @GetMapping("/status")
    public ResponseEntity<?> getMotionSensorData(
        @AuthenticationPrincipal String authorization
    ) {
        /*
         * Get data from DB
         */
        List<Sensor> sensors = sensorService.getSensorsByUserId(
            UUID.fromString(authorization)
        );
        List<SensorDTO> sensorDataList = new ArrayList<>();

        sensors
            .stream()
            .forEach(sensor -> {
                SensorDTO dto = new SensorDTO();

                dto.setId(sensor.getId());
                dto.setType(sensor.getType());
                dto.setName(sensor.getName());
                dto.setThreshold(sensor.getThreshold());

                /*
                 * Get all sensor values for the current sensor
                 */
                List<SensorValue> values =
                    sensorValueService.getAllSensorValues(
                        sensor.getId(),
                        5 /* limit to 5 values for each sensor */
                    );
                List<SensorValueDTO> valueDTOs = new ArrayList<>();

                values
                    .stream()
                    .forEach(value -> {
                        SensorValueDTO valueDTO = new SensorValueDTO();
                        valueDTO.setId(value.getId().toString());
                        valueDTO.setSensorId(
                            value.getSensor().getId().toString()
                        );
                        valueDTO.setRawValue(value.getRawValue());
                        valueDTO.setLastUpdated(value.getLastUpdated());
                        valueDTOs.add(valueDTO);
                    });

                dto.setValues(valueDTOs);
                sensorDataList.add(dto);
            });

        return ResponseEntity.ok(sensorDataList);
    }

    /*
     * Get all sensor data values
     */
    @GetMapping("/status/{sensorId}")
    public ResponseEntity<?> getSensorData(
        @PathVariable String sensorId,
        @AuthenticationPrincipal String authorization
    ) {
        Sensor sensor = sensorService
            .getSensorById(UUID.fromString(sensorId))
            .orElseThrow(() -> new RuntimeException("Sensor not found"));

        /*
         * Set the sensor data to response DTO
         */
        SensorDTO sensorRequest = new SensorDTO();
        sensorRequest.setId(sensor.getId());
        sensorRequest.setType(sensor.getType());
        sensorRequest.setName(sensor.getName());
        sensorRequest.setThreshold(sensor.getThreshold());

        /*
         * Get values from the sensor
         */
        List<SensorValue> values = sensorValueService.getAllSensorValues(
            sensor.getId(),
            300 /* limit to 300 values */
        );

        List<SensorValueDTO> valueDTOs = new ArrayList<>();
        values
            .stream()
            .forEach(value -> {
                SensorValueDTO valueDTO = new SensorValueDTO();
                valueDTO.setId(value.getId().toString());
                valueDTO.setSensorId(value.getSensor().getId().toString());
                valueDTO.setRawValue(value.getRawValue());
                valueDTO.setLastUpdated(value.getLastUpdated());

                valueDTOs.add(valueDTO);
            });

        sensorRequest.setValues(valueDTOs);

        return ResponseEntity.ok(sensorRequest);
    }

    /*
     * Implement endpoint to add to database a new sensor with the following parameters: type, name, isOn
     */
    @PostMapping("/add")
    public ResponseEntity<?> addSensor(
        @RequestBody SensorRequest sensorRequest,
        @AuthenticationPrincipal String authorization
    ) {
        /*
         * Get owner data
         */
        User owner = userService
            .findById(UUID.fromString(authorization))
            .orElseThrow(() -> new RuntimeException("User not found"));

        /*
         * Save the sensor to the database using SensorService.
         */
        Sensor sensor = new Sensor();
        sensor.setType(sensorRequest.getType());
        sensor.setName(sensorRequest.getName());
        sensor.setUser(owner);

        Sensor savedSensor = sensorService.SaveSensor(sensor);

        if (savedSensor.getId() == null) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("message", "Failed to add sensor");

            // return ResponseEntity.ok(sensor);
            return ResponseEntity.badRequest().body(errorResponse);
        }

        /*
         * Return the previously saved sensor as a response to the frontend, including its generated ID.
         */
        SensorDTO savedSensorDTO = new SensorDTO();
        savedSensorDTO.setId(savedSensor.getId());
        savedSensorDTO.setType(savedSensor.getType());
        savedSensorDTO.setName(savedSensor.getName());
        savedSensorDTO.setThreshold(savedSensor.getThreshold());
        savedSensorDTO.setValues(new ArrayList<>());

        return ResponseEntity.ok(savedSensorDTO);
    }

    /*
     * Endpoint to add values and register sensor data
     */
    @PostMapping("/data")
    public ResponseEntity<?> addSensorData(
        @RequestBody SensorValueDTO sensorDataRequest,
        @AuthenticationPrincipal String authorization
    ) {
        /*
         * Convert the authorization header to UUID
         */
        UUID userId = UUID.fromString(authorization);

        /*
         * Get the sensor by ID
         */
        Sensor sensor = sensorService
            .getSensorById(UUID.fromString(sensorDataRequest.getSensorId()))
            .orElseThrow(() -> new RuntimeException("Sensor not found"));

        /*
         * Check if the sensor belongs to the user
         */
        if (!sensor.getUser().getId().equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of(
                    "message",
                    "You do not have permission to add data to this sensor"
                )
            );
        }

        /*
         * Save the sensor data
         */
        SensorValue sensorData = new SensorValue();
        sensorData.setSensor(sensor);
        sensorData.setRawValue(sensorDataRequest.getRawValue());

        sensorValueService.saveSensorValue(sensorData);

        /*
         * Sensor data to response
         */
        SensorValueDTO responseDTO = new SensorValueDTO();
        responseDTO.setId(sensorData.getId().toString());
        responseDTO.setSensorId(sensorData.getSensor().getId().toString());
        responseDTO.setRawValue(sensorData.getRawValue());
        responseDTO.setLastUpdated(sensorData.getLastUpdated());

        /*
         * Send the new sensor data to the frontend using WebSocket
         */
        messagingTemplate.convertAndSend(
            "/topic/sensors/" + sensor.getUser().getId(),
            responseDTO
        );

        return ResponseEntity.ok(responseDTO);
    }

    /*
     * Update sensor threshold
     * The endpoint should allow the user to update the threshold value for a specific sensor. The request should include the sensor ID and the new threshold value. The response should confirm that the threshold has been updated successfully.
     *  {
     *   "sensorId": "6cbea991-e442-4eaf-86a2-5e4d098149b2",
     *   "thresholdValue": 30
     * }
     */
    @PostMapping("/update-threshold")
    public ResponseEntity<?> Updatethreshold(
        @RequestBody ThresholdRequestDTO threshold
    ) {
        Optional<Sensor> sensor = sensorService.getSensorById(
            UUID.fromString(threshold.getSensorId())
        );

        sensor.orElseThrow(() -> new RuntimeException("Sensor not found"));

        sensor.ifPresent(s -> {
            s.setThreshold(threshold.getThresholdValue());
            sensorService.SaveSensor(s);
        });

        return ResponseEntity.ok(
            Map.of("message", "Threshold updated successfully")
        );
    }
}
