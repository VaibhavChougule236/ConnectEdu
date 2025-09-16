//package com.campusconnect.eventservice.service;
//
//import com.campusconnect.eventservice.client.CertificateClient;
//import com.campusconnect.eventservice.entity.Event;
//import com.campusconnect.eventservice.entity.EventParticipant;
//import com.campusconnect.eventservice.repository.EventRepository;
//import jakarta.transaction.Transactional;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//
//import java.time.LocalDateTime;
//import java.util.List;
//
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class CertificateScheduler {
//
//    private final EventRepository eventRepository;
//    private final CertificateClient certificateClient;
//
//    /**
//     * Run every day at 12:05 AM
//     */
//    @Scheduled(cron = "0 5 0 * * *") 
//    @Transactional
//    public void generateCertificatesForPastEvents() {
//        LocalDateTime now = LocalDateTime.now();
//
//        List<Event> pastEvents = eventRepository.findByDateBeforeAndCertificatesGeneratedFalse(now);
//
//        for (Event event : pastEvents) {
//            log.info("Generating certificates for event {}", event.getName());
//
//            for (EventParticipant participant : event.getParticipants()) {
//                try {
//                    certificateClient.generateAndSend(event.getId(), participant.getUserId());
//                    log.info("Certificate generated & sent for user {} in event {}", participant.getUserId(), event.getId());
//                } catch (Exception e) {
//                    log.error("Failed to generate/send certificate for user {} in event {}", participant.getUserId(), event.getId(), e);
//                }
//            }
//
//            event.setCertificatesGenerated(true);
//            eventRepository.save(event);
//        }
//    }
//}