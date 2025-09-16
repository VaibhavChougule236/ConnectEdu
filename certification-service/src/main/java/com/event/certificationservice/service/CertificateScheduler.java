package com.event.certificationservice.service;

import com.event.certificationservice.client.EventClient;
import com.event.certificationservice.dto.EventResponseDto;
import com.event.certificationservice.dto.ParticipantResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class CertificateScheduler {

    private final EventClient eventClient;
    private final CertificateService certificateService;

    public CertificateScheduler(EventClient eventClient, CertificateService certificateService) {
        this.eventClient = eventClient;
        this.certificateService = certificateService;
    }

    @Scheduled(cron = "0 0 10 * * *") // daily 10AM
    public void issueCertificates() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        List<EventResponseDto> events = eventClient.getEventsByDate(yesterday.toString());

        for (EventResponseDto event : events) {
            List<ParticipantResponseDto> participants =
                    eventClient.getEventParticipants(event.getClubId(), event.getId());

            for (ParticipantResponseDto participant : participants) {
                certificateService.generateSaveAndSend(event.getId(), participant.getUserId());
                System.out.println("Certificate issued for user " + participant.getUserId() + " in event " + event.getId());
            }
        }
    }
}
