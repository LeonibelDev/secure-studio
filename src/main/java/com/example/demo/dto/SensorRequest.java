package com.example.demo.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SensorRequest {
	private UUID userId;
	private String type;
	private String name;
}
