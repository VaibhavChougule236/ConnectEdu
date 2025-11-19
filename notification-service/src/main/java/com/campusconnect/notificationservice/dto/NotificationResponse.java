package com.campusconnect.notificationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationResponse {
    private String details;
    private Integer enqueueCount;

    public static NotificationResponse error(String message) {
        return NotificationResponse.builder()
                .details(message)
                .enqueueCount(0)
                .build();
    }
}
