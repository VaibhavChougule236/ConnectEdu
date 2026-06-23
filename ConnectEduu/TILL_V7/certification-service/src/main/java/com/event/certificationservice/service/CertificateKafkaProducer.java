package com.event.certificationservice.service;

import com.event.certificationservice.dto.CertificateNotificationRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateKafkaProducer {


    public void sendCertificateNotification(CertificateNotificationRequest request) {
        log.info("Sending certificate notification: {}");
        try {
            // Send the request object to the specified Kafka topic.
            // Spring Boot will automatically serialize this object to JSON.
            kafkaTemplate.send(TOPIC, request);
            log.info("Successfully sent certificate message for user {} .", request.getUserId());
        } catch (Exception e) {
            log.error("Failed to send certificate notification for user {}: {}", request.getUserId(), e.getMessage());
        }
    }
}