package com.event.certificationservice.service;

import com.event.certificationservice.dto.CertificateConfigDto;
import com.event.certificationservice.dto.CertificateNotificationRequest;
import com.event.certificationservice.dto.EventResponseDto;
import com.event.certificationservice.dto.UserResponseDto;
import com.event.certificationservice.entity.Certificate;
import com.event.certificationservice.entity.EventCertificateConfig;
import com.event.certificationservice.enums.CertificateTemplateType;
import com.event.certificationservice.repository.CertificateRepository;
import com.event.certificationservice.client.UserClient;
import com.event.certificationservice.client.EventClient;
import com.event.certificationservice.repository.EventCertificateConfigRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.sf.jasperreports.engine.*;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class CertificateService {

    private final CertificateRepository certificateRepository;
    private final UserClient userClient;
    private final EventClient eventClient;
    private final CertificateKafkaProducer certificateKafkaProducer;
    private final EventCertificateConfigRepository configRepository;

    public void saveConfig(Long eventId, CertificateTemplateType templateType) {
        EventCertificateConfig config = configRepository.findByEventId(eventId)
                .orElse(new EventCertificateConfig());
        config.setEventId(eventId);
        config.setTemplateType(templateType);
        configRepository.save(config);
    }

    public EventCertificateConfig getConfig(Long eventId) {
        return configRepository.findByEventId(eventId).orElse(null);
    }

    public byte[] generateCertificatePdf(Long eventId, Long userId) throws JRException {
        try {
            UserResponseDto user = userClient.getUserById(userId);
            EventResponseDto event = eventClient.getEventById(eventId);

            // 1. Get Config
            EventCertificateConfig config = configRepository.findByEventId(eventId)
                    .orElseThrow(() -> new RuntimeException("No certificate template selected for event " + eventId));

            CertificateTemplateType template = config.getTemplateType();



    private InputStream getResourceStream(String classpathPath) {
        InputStream is = getClass().getClassLoader().getResourceAsStream(classpathPath);
        if (is == null) {
            throw new IllegalArgumentException("Resource not found in classpath: " + classpathPath);
        }
        return is;
    }


    public Certificate generateSaveAndSend(Long eventId, Long userId) {

        byte[] pdfBytes;
        try {
            pdfBytes = generateCertificatePdf(eventId, userId);
        } catch (JRException e) {
            log.error("Failed to generate PDF bytes for user {}: {}", userId, e.getMessage());
            throw new RuntimeException("Failed to generate PDF.", e);
        }

        Certificate certificate = findOrCreateAndUploadCertificate(eventId, userId, pdfBytes);

        UserResponseDto user = userClient.getUserById(userId);
        EventResponseDto event = eventClient.getEventById(eventId);
        log.info("Certificate email notification has been queued for user {}.", userId);

        return certificate;
    }

    public byte[] getCertificateForDownload(Long eventId, Long userId) {
        EventResponseDto event = eventClient.getEventById(eventId);
        LocalDate eventDate = event.getDate();
        LocalDateTime activationTime = LocalDateTime.of(eventDate, LocalTime.of(16, 0));

        if (LocalDateTime.now().isBefore(activationTime)) {
            throw new IllegalStateException("Certificate is not yet available for download. Please check back after 7 PM on the event date.");
        }

        Certificate certificate = findOrCreateAndUploadCertificate(eventId, userId, null);

    }


    private Certificate findOrCreateCertificate(Long eventId, Long userId) {
        Optional<Certificate> existingCert = certificateRepository.findByEventIdAndUserId(eventId, userId);
        if (existingCert.isPresent()) {
            log.info("Found existing certificate for user {} and event {}.", userId, eventId);
            return existingCert.get();
        }

        log.info("No existing certificate found. Generating and uploading new one for user {} and event {}.", userId, eventId);
        try {
            byte[] pdfBytes = generateCertificatePdf(eventId, userId);
            String fileName = "event_" + eventId + "_user_" + userId + ".pdf";


            Certificate certificate = new Certificate();
            certificate.setEventId(eventId);
            certificate.setUserId(userId);
            certificate.setIssuedAt(LocalDateTime.now());

            return certificateRepository.save(certificate);

        } catch (Exception e) {
            log.error("Error in findOrCreateCertificate: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }


    public void generateAndNotifyParticipant(Long eventId, Long userId) {
        if (certificateRepository.existsByEventIdAndUserId(eventId, userId)) {
            log.warn("Certificate for user {} and event {} already exists. Skipping email notification.", userId, eventId);
            return;
        }

        log.info("Generating and sending new certificate for user {} and event {}.", userId, eventId);
        generateSaveAndSend(eventId, userId);
    }


    private Certificate findOrCreateAndUploadCertificate(Long eventId, Long userId, byte[] preGeneratedPdfBytes) {
        Optional<Certificate> existingCertOpt = certificateRepository.findByEventIdAndUserId(eventId, userId);

        if (existingCertOpt.isPresent() && existingCertOpt.get().getFilePath().startsWith("https://")) {
            log.info("Found existing user {} and event {}.", userId, eventId);
            return existingCertOpt.get();
        }

        log.info("new one for user {} and event {}.", userId, eventId);
        try { byte[] pdfBytes = (preGeneratedPdfBytes != null) ? preGeneratedPdfBytes : generateCertificatePdf(eventId, userId);

            String fileName = "event_" + eventId + "_user_" + userId + ".pdf";

            Certificate certificate = existingCertOpt.orElse(new Certificate());
            certificate.setEventId(eventId);
            certificate.setUserId(userId);
            certificate.setFilePath(fileUrl);
            certificate.setIssuedAt(LocalDateTime.now());

            return certificateRepository.save(certificate);

        } catch (Exception e) {
            log.error("Error in findOrCreateAndUploadCertificate: {}", e.getMessage());
            throw new RuntimeException(e);
        }
    }

}