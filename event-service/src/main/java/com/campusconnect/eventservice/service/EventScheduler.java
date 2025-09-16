package com.campusconnect.eventservice.service;

import com.campusconnect.eventservice.entity.Event;
import com.campusconnect.eventservice.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventScheduler {

    private final EventRepository eventRepository;
    private final EventService eventService;

    /**
     * Runs every midnight (00:00) to check for completed events
     */
    @Scheduled(cron = "0 0 0 * * *") // every day at midnight
    public void processCompletedEvents() {
        LocalDateTime now = LocalDateTime.now();

        log.info("🔄 Checking for events to complete at {}", now);

        // Fetch events whose date is in past and not yet completed
        List<Event> pastEvents = eventRepository.findByDateBeforeAndCompletedFalse(now);

        for (Event event : pastEvents) {
            log.info("✅ Completing event: {}", event.getName());
            eventService.completeEventAndSendCertificates(event.getId());
        }
    }
}