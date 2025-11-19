package com.campusconnect.userservice.dto;

import java.time.LocalDateTime;


import lombok.Data;

@Data
public class UserDto {
    private Long id;
    private String name;
    private String email;
    private String department;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}