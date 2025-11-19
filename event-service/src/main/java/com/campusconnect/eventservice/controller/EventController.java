
package com.campusconnect.eventservice.controller;

import com.campusconnect.eventservice.client.ClubClient;
import com.campusconnect.eventservice.dto.*;
import com.campusconnect.eventservice.entity.Event;
import com.campusconnect.eventservice.service.EventService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.campusconnect.eventservice.client.NotificationClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import com.campusconnect.eventservice.service.CloudinaryService;

import java.util.concurrent.CompletableFuture;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
@RestController
@RequestMapping("/api/clubs")
@RequiredArgsConstructor
@Slf4j
public class EventController {

    private final EventService eventService;
    private final NotificationClient notificationClient;
    private final CloudinaryService cloudinaryService;
    private ClubClient clubClient;

    @PostMapping(value = "/admin/{clubId}/events", consumes = { MediaType.MULTIPART_FORM_DATA_VALUE })
    public ResponseEntity<?> createEvent(
            @PathVariable Long clubId,
            @RequestPart("event") String event,
            @RequestPart("banner") MultipartFile banner,
            HttpServletRequest request) {

        System.out.println("CONTENT TYPE = " + request.getContentType());

        return ResponseEntity.ok("OK");
    }

    @Async
    public CompletableFuture<Void> sendEventCreatedNotificationAsync(EventResponseDto event) {
        try {
            notificationClient.notifyEventCreated(event);
        } catch (Exception e) {
            log.error("Notification failed!", e);
        }
        return CompletableFuture.completedFuture(null);
    }

    @GetMapping("/{clubId}/events")
    public ResponseEntity<List<EventResponseDto>> getClubEvents(@PathVariable Long clubId) {
        return ResponseEntity.ok(eventService.getClubEvents(clubId));
    }

    @GetMapping("/{clubId}/events/{eventId}")
    public ResponseEntity<EventResponseDto> getClubEventById(
            @PathVariable Long clubId,
            @PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getClubEventById(clubId, eventId));
    }
    
    @PutMapping(
            value = "/{clubId}/events/{eventId}",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<EventResponseDto> updateEvent(
            @PathVariable Long clubId,
            @PathVariable Long eventId,
            @RequestPart("event") EventRequestDto eventRequestDto,
            @RequestPart(value = "banner", required = false) MultipartFile banner) {

        return ResponseEntity.ok(
                eventService.updateClubEvent(clubId, eventId, eventRequestDto, banner)
        );
    }

    @DeleteMapping("/{clubId}/events/{eventId}")
    public ResponseEntity<Void> deleteClubEvent(
            @PathVariable Long clubId,
            @PathVariable Long eventId) {
        eventService.deleteClubEvent(clubId, eventId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{clubId}/events/{eventId}/participants")
    public ResponseEntity<ParticipantResponseDto> addParticipantToEvent(
            @PathVariable Long clubId,
            @PathVariable Long eventId,
            @RequestBody EventParticipationDTO participantRequestDto) {
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(eventService.addParticipantToEvent(clubId, eventId, participantRequestDto));
    }

    @GetMapping("/{clubId}/events/{eventId}/participants")
    public ResponseEntity<List<ParticipantResponseDto>> getEventParticipants(
            @PathVariable Long clubId,
            @PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getEventParticipants(clubId, eventId));
    }

    @DeleteMapping("/{clubId}/events/{eventId}/participants/{userId}")
    public ResponseEntity<Void> removeParticipantFromEvent(
            @PathVariable Long clubId,
            @PathVariable Long eventId,
            @PathVariable Long userId) {
        eventService.removeParticipantFromEvent(clubId, eventId, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/events/{eventId}/details")
    public ResponseEntity<EventResponseDto> getEventDetails(@PathVariable Long eventId) {
        return ResponseEntity.ok(eventService.getEventById(eventId));
    }

    @PostMapping("/events/{eventId}/complete")
    public ResponseEntity<Void> completeEventAndSendCertificates(@PathVariable Long eventId) {
        eventService.completeEventAndSendCertificates(eventId);
        return ResponseEntity.ok().build();
    }
}
