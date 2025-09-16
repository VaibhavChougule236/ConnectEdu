package com.campusconnect.clubservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ClubResponseDto {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}