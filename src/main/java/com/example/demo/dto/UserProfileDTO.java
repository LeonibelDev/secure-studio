package com.example.demo.dto;

import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UserProfileDTO {

    private UUID id;
    private String username;
    private String email;
}
