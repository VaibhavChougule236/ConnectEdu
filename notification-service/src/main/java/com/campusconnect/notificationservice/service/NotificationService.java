package com.campusconnect.notificationservice.service;

import com.campusconnect.notificationservice.dto.*;
import com.campusconnect.notificationservice.entity.NotificationLog;
import com.campusconnect.notificationservice.entity.NotificationRequest;
import com.campusconnect.notificationservice.exception.UserNotFoundException;
import com.campusconnect.notificationservice.feign.UserClient;
import com.campusconnect.notificationservice.feign.ClubClient;
import com.campusconnect.notificationservice.feign.EventClient;
import com.campusconnect.notificationservice.repository.NotificationLogRepository;
import com.campusconnect.notificationservice.repository.NotificationRequestRepository;
import feign.FeignException;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

	private final EmailSenderService emailSenderService;
	private final NotificationLogRepository logRepository;
	private final NotificationRequestRepository requestRepository;
	private final UserClient userClient;
	private final ClubClient clubClient;
	private final EventClient eventClient;

	private final JavaMailSender mailSender;

	/**
	 * Notify when a user registers
	 */
	public NotificationResponse notifyUserRegistered(UserRegisteredRequest request) {
		if (request.getRequestId() != null && requestRepository.existsByRequestId(request.getRequestId())) {
			NotificationRequest existing = requestRepository.findByRequestId(request.getRequestId()).get();
			NotificationResponse response = new NotificationResponse();
			response.setDetails("notifications already processed");
			response.setEnqueueCount(existing.getProcessedCount());
			return response;
		}

		try {
			UserDto user = userClient.getInternalUserById(request.getUserId());

			Map<String, Object> variables = new HashMap<>();
			variables.put("name", user.getName());
			variables.put("email", user.getEmail());

			sendNotificationAsync("WELCOME_USER", user.getEmail(), variables, user.getId());

			if (request.getRequestId() != null) {
				NotificationRequest notificationRequest = new NotificationRequest();
				notificationRequest.setRequestId(request.getRequestId());
				notificationRequest.setNotificationType("USER_REGISTERED");
				notificationRequest.setProcessedCount(1);
				notificationRequest.setUserId(user.getId());
				notificationRequest.setCreatedAt(LocalDateTime.now());
				requestRepository.save(notificationRequest);
			}

			NotificationResponse response = new NotificationResponse();
			response.setDetails("notifications enqueued");
			response.setEnqueueCount(1);
			return response;

		} catch (FeignException.NotFound e) {
			throw new UserNotFoundException("User not found with id: " + request.getUserId());
		}
	}

	/**
	 * Notify club members when a new event is created
	 */
//	public NotificationResponse notifyEventCreated(EventResponseDto eventDto) {
//		// ✅ Build EventCreatedNotifyRequest inside notification-service
//		EventCreatedNotifyRequest request = new EventCreatedNotifyRequest();
//		request.setRequestId("event-created-" + eventDto.getId()); // auto-generate requestId
//		request.setEventId(eventDto.getId());
//		request.setTitle(eventDto.getName());
//		request.setDescription(eventDto.getDescription());
//		request.setStartDate(eventDto.getDate());
//		request.setLocation(eventDto.getLocation());
//		request.setClubId(eventDto.getClubId());
//
//		// 🔽 reuse your old logic (send to all club members)
//		if (requestRepository.existsByRequestId(request.getRequestId())) {
//			NotificationRequest existing = requestRepository.findByRequestId(request.getRequestId()).get();
//			NotificationResponse response = new NotificationResponse();
//			response.setDetails("notifications already processed");
//			response.setEnqueueCount(existing.getProcessedCount());
//			return response;
//		}
//
//		try {
//			List<ClubMemberDto> members = clubClient.getClubMembers(request.getClubId());
//			int count = 0;
//
//			for (ClubMemberDto member : members) {
//				try {
//					UserDto user = userClient.getUser(member.getUserId());
//					Map<String, Object> variables = new HashMap<>();
//					variables.put("name", user.getName());
//					variables.put("eventTitle", request.getTitle());
//					variables.put("eventDate",
//							request.getStartDate() != null ? request.getStartDate().toString() : "TBD");
//					variables.put("location", request.getLocation());
//					variables.put("clubName", "Club");
//
//					sendNotificationAsync("EVENT_CREATED", user.getEmail(), variables, user.getId());
//					count++;
//				} catch (FeignException.NotFound e) {
//					log.warn("User not found for member: {}", member.getUserId());
//				}
//			}
//
//			NotificationRequest notificationRequest = new NotificationRequest();
//			notificationRequest.setRequestId(request.getRequestId());
//			notificationRequest.setNotificationType("EVENT_CREATED");
//			notificationRequest.setProcessedCount(count);
//			notificationRequest.setCreatedAt(LocalDateTime.now());
//			requestRepository.save(notificationRequest);
//
//			NotificationResponse response = new NotificationResponse();
//			response.setDetails("notifications enqueued");
//			response.setEnqueueCount(count);
//			return response;
//
//		} catch (FeignException.NotFound e) {
//			throw new RuntimeException("Club not found with id: " + request.getClubId());
//		}
//	}

	public NotificationResponse notifyEventCreated(EventResponseDto eventDto) {
		String requestId = "event-created-" + eventDto.getId();

		if (requestRepository.existsByRequestId(requestId)) {
			NotificationRequest existing = requestRepository.findByRequestId(requestId).get();
			NotificationResponse response = new NotificationResponse();
			response.setDetails("notifications already processed");
			response.setEnqueueCount(existing.getProcessedCount());
			return response;
		}

		try {
			List<ClubMemberDto> members = clubClient.getClubMembers(eventDto.getClubId());
			int count = 0;

			for (ClubMemberDto member : members) {
				try {
					UserDto user = userClient.getInternalUserById(member.getUserId());
					Map<String, Object> variables = new HashMap<>();
					variables.put("name", user.getName());
					variables.put("eventTitle", eventDto.getName());
					variables.put("eventDate", eventDto.getDate() != null ? eventDto.getDate().toString() : "TBD");
					variables.put("location", eventDto.getLocation());
					variables.put("clubName", "Club");

					sendNotificationAsync("EVENT_CREATED", user.getEmail(), variables, user.getId());
					count++;
				} catch (FeignException.NotFound e) {
					log.warn("User not found for member: {}", member.getUserId());
				}
			}

			NotificationRequest notificationRequest = new NotificationRequest();
			notificationRequest.setRequestId(requestId);
			notificationRequest.setNotificationType("EVENT_CREATED");
			notificationRequest.setProcessedCount(count);
			notificationRequest.setCreatedAt(LocalDateTime.now());
			requestRepository.save(notificationRequest);

			NotificationResponse response = new NotificationResponse();
			response.setDetails("notifications enqueued");
			response.setEnqueueCount(count);
			return response;

		} catch (FeignException.NotFound e) {
			throw new RuntimeException("Club not found with id: " + eventDto.getClubId());
		}
	}

	/**
	 * Notify a user when they participate in an event
	 */

//	public NotificationResponse notifyEventParticipation(EventParticipationDTO request) {
//
//		log.info("Received participation notification request: userId={}, eventId={}", request.getUserId(),
//				request.getEventId());
//		// Check if notification already sent
//		boolean alreadySent = requestRepository.existsByNotificationTypeAndUserIdAndEventId("EVENT_PARTICIPATION",
//				request.getUserId(), request.getEventId());
//
//		if (alreadySent) {
//			NotificationResponse response = new NotificationResponse();
//			response.setDetails("participation notification already sent");
//			response.setEnqueueCount(1);
//			return response;
//		}
//
//		try {
//			// Fetch user
//			UserDto user = userClient.getInternalUserById(request.getUserId());
//			log.info("Preparing participation email for user: {}", user.getEmail());
//
//			EventResponseDto eventDetails = eventClient.getEventById(request.getEventId());
//			log.info("Fetched event details: {}", eventDetails.getName());
//
//			String subject = "You are registered for " + eventDetails.getName();
//
//			String body = "<h1>Hello " + user.getName() + ",</h1>" + "<p>You have successfully registered for <b>"
//					+ eventDetails.getName() + "</b>.</p>" + "<p><b>Event Details:</b></p>" + "<ul>"
//					+ "<li><b>Date:</b> "
//					+ (eventDetails.getDate() != null
//							? eventDetails.getDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
//							: "TBD")
//					+ "</li>" + "<li><b>Location:</b> " + eventDetails.getLocation() + "</li>" + "</ul>"
//					+ "<p>We look forward to seeing you 🎉</p>";
//
//			// Save email log
//			NotificationLog logEntry = new NotificationLog();
//			logEntry.setUserId(user.getId());
//			logEntry.setToEmail(user.getEmail());
//			logEntry.setSubject(subject);
//			logEntry.setBody(body);
//
//			NotificationLog savedLog = logRepository.save(logEntry);
//
//			// Send email async
//			emailSenderService.sendEmailAsync(savedLog);
//			log.info("✅ Participation email sent to {}", user.getEmail());
//
//			// Save notification record
//			NotificationRequest notificationRequest = new NotificationRequest();
//			notificationRequest.setUserId(user.getId());
//			notificationRequest.setEventId(request.getEventId());
//			notificationRequest.setCreatedAt(LocalDateTime.now());
//			notificationRequest.setNotificationType("EVENT_PARTICIPATION");
//			notificationRequest.setRequestId(UUID.randomUUID().toString()); // unique for this user+event
//			notificationRequest.setProcessedCount(1);
//
//			requestRepository.save(notificationRequest);
//
//			NotificationResponse response = new NotificationResponse();
//			response.setDetails("participation notification enqueued");
//			response.setEnqueueCount(1);
//			return response;
//
//		} catch (FeignException.NotFound e) {
//			throw new UserNotFoundException("User not found with id: " + request.getUserId());
//		}
//	}

	public NotificationResponse notifyEventParticipation(EventParticipationDTO request) {
		log.info("Received participation notification request: userId={}, eventId={}", request.getUserId(),
				request.getEventId());

		NotificationResponse response = new NotificationResponse();

		// Prevent duplicate notifications (fast check)
		boolean alreadySent = requestRepository.existsByNotificationTypeAndUserIdAndEventId("EVENT_PARTICIPATION",
				request.getUserId(), request.getEventId());

		if (alreadySent) {
			response.setDetails("participation notification already sent");
			response.setEnqueueCount(1);
			return response;
		}

		UserDto user = null;
		EventResponseDto eventDetails = null;

		try {
			// 1) fetch user (internal)
			user = userClient.getInternalUserById(request.getUserId());
			if (user == null) {
				log.warn("UserClient returned null for id={}", request.getUserId());
				throw new UserNotFoundException("User not found with id: " + request.getUserId());
			}
			log.debug("User fetched: {}", user);

			// 2) fetch event
			eventDetails = eventClient.getEventById(request.getEventId());
			if (eventDetails == null) {
				log.warn("EventClient returned null for id={}", request.getEventId());
				response.setDetails("event not found");
				response.setEnqueueCount(0);
				return response;
			}
			log.debug("Event fetched: {}", eventDetails.getName());

		} catch (FeignException.NotFound fnf) {
			log.warn("Feign NotFound while fetching user/event: {}", fnf.getMessage(), fnf);
			throw new UserNotFoundException("User or event not found for provided ids");
		} catch (FeignException.Forbidden fbd) {
			log.error("Feign Forbidden (403) when calling dependent service: {}", fbd.getMessage(), fbd);
			response.setDetails("dependent service denied access (403)");
			response.setEnqueueCount(0);
			return response;
		} catch (FeignException fe) {
			log.error("Feign exception calling dependent service: {}", fe.getMessage(), fe);
			response.setDetails("error calling dependent service: " + fe.status());
			response.setEnqueueCount(0);
			return response;
		} catch (Exception ex) {
			log.error("Unexpected error fetching user/event: {}", ex.getMessage(), ex);
			response.setDetails("internal error fetching user/event");
			response.setEnqueueCount(0);
			return response;
		}

		// Build subject/body
		try {
			String subject = "You are registered for " + eventDetails.getName();

			String eventDateFormatted = "TBD";
			if (eventDetails.getDate() != null) {
				try {
					eventDateFormatted = eventDetails.getDate()
							.format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"));
				} catch (Exception fmtEx) {
					log.warn("Could not format event date: {}", fmtEx.getMessage(), fmtEx);
				}
			}

			String body = "<h1>Hello " + user.getName() + ",</h1>" + "<p>You have successfully registered for <b>"
					+ eventDetails.getName() + "</b>.</p>" + "<p><b>Event Details:</b></p><ul>" + "<li><b>Date:</b> "
					+ eventDateFormatted + "</li>" + "<li><b>Location:</b> "
					+ (eventDetails.getLocation() == null ? "TBD" : eventDetails.getLocation()) + "</li>"
					+ "</ul><p>We look forward to seeing you 🎉</p>";

			// Save email log (transactional boundary is optional)
			NotificationLog logEntry = new NotificationLog();
			logEntry.setUserId(user.getId());
			logEntry.setToEmail(user.getEmail());
			logEntry.setSubject(subject);
			logEntry.setBody(body);

			NotificationLog savedLog = logRepository.save(logEntry);
			log.info("NotificationLog saved id={}", savedLog.getId());

			// Send email async (survive failure)
			try {
				emailSenderService.sendEmailAsync(savedLog);
				log.info("Participation email queued for {}", user.getEmail());
			} catch (Exception sendEx) {
				log.error("Failed to queue/send email for user {}: {}", user.getEmail(), sendEx.getMessage(), sendEx);
				// we won't fail the whole notification flow here; we record request and
				// continue
			}

			// Save request record (idempotency)
			NotificationRequest notificationRequest = new NotificationRequest();
			notificationRequest.setUserId(user.getId());
			notificationRequest.setEventId(request.getEventId());
			notificationRequest.setCreatedAt(LocalDateTime.now());
			notificationRequest.setNotificationType("EVENT_PARTICIPATION");
			notificationRequest.setRequestId(UUID.randomUUID().toString());
			notificationRequest.setProcessedCount(1);
			requestRepository.save(notificationRequest);
			log.info("NotificationRequest saved for user={}, event={}", user.getId(), request.getEventId());

			response.setDetails("participation notification enqueued");
			response.setEnqueueCount(1);
			return response;

		} catch (Exception ex) {
			log.error("Failed to prepare/send participation notification: {}", ex.getMessage(), ex);
			// If DB write fails or other, return a friendly response
			response.setDetails("failed to enqueue notification: " + ex.getMessage());
			response.setEnqueueCount(0);
			return response;
		}
	}

	public NotificationResponse notifyClubMemberAdded(ClubMemberAddedRequest request) {
		String requestId = "club-member-added-" + request.getUserId() + "-" + request.getClubId();

		if (requestRepository.existsByRequestId(requestId)) {
			NotificationResponse response = new NotificationResponse();
			response.setDetails("club member notification already sent");
			response.setEnqueueCount(1);
			return response;
		}

		try {
			// Fetch user
			UserDto user = userClient.getInternalUserById(request.getUserId());

			// Fetch club
			ClubResponseDto club = clubClient.getClubById(request.getClubId());

			String subject = "🎉 Welcome to " + club.getName();
			String body = "<h2>Hello " + user.getName() + ",</h2>" + "<p>Congratulations! You are now a member of <b>"
					+ club.getName() + "</b>.</p>" + "<p>Your role: <b>" + request.getRole() + "</b></p>"
					+ "<p>We’re excited to have you onboard 🚀</p>";

			// Save log
			NotificationLog logEntry = new NotificationLog();
			logEntry.setUserId(user.getId());
			logEntry.setToEmail(user.getEmail());
			logEntry.setSubject(subject);
			logEntry.setBody(body);
			NotificationLog savedLog = logRepository.save(logEntry);

			// Send email async
			emailSenderService.sendEmailAsync(savedLog);

			// Save request
			NotificationRequest notificationRequest = new NotificationRequest();
			notificationRequest.setRequestId(requestId);
			notificationRequest.setNotificationType("CLUB_MEMBER_ADDED");
			notificationRequest.setUserId(user.getId());
			notificationRequest.setProcessedCount(1);
			notificationRequest.setCreatedAt(LocalDateTime.now());
			requestRepository.save(notificationRequest);

			NotificationResponse response = new NotificationResponse();
			response.setDetails("club member notification enqueued");
			response.setEnqueueCount(1);
			return response;

		} catch (FeignException.NotFound e) {
			throw new RuntimeException("User or Club not found");
		}
	}

	public void sendCertificateEmail(CertificateNotificationRequest request) {
		try {
			MimeMessage mimeMessage = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true, "UTF-8");

			helper.setTo(request.getUserEmail());
			helper.setSubject("Your Certificate — " + request.getEventName());
			String text = "Dear " + request.getUserName() + ",\n\n"
					+ "Please find attached your certificate for the event \"" + request.getEventName() + "\" held on "
					+ request.getEventDate() + ".\n\n" + "Regards,\nCampus Club";
			helper.setText(text);

			// Attach the PDF
			ByteArrayResource pdfResource = new ByteArrayResource(request.getPdfBytes());
			helper.addAttachment("Certificate_" + request.getEventName().replaceAll("\\s+", "_") + ".pdf", pdfResource);

			mailSender.send(mimeMessage);
			log.info("Certificate email sent to {}", request.getUserEmail());
		} catch (MessagingException e) {
			log.error("Failed to send certificate email to {}: {}", request.getUserEmail(), e.getMessage(), e);
			throw new RuntimeException("Failed to send email", e);
		}
	}

	@Async
	public CompletableFuture<Void> sendNotificationAsync(String templateCode, String toEmail,
			Map<String, Object> variables, Long userId) {
		log.info("Sending notification to email: {}", toEmail);
		try {

			String subject;
			String body;

			// Choose template logic
			switch (templateCode) {
			case "WELCOME_USER":
				subject = "Welcome to CampusConnect, " + variables.getOrDefault("name", "User") + "!";
				body = "<h1>Hello " + variables.getOrDefault("name", "User") + "</h1>"
						+ "<p>Welcome to CampusConnect 🎉</p>" + "<p>Your registered email is: "
						+ variables.getOrDefault("email", "unknown") + "</p>";
				break;

			case "EVENT_CREATED":
				subject = "🎉 Congratulations! " + variables.getOrDefault("eventTitle", "An event")
						+ " has been created under " + variables.getOrDefault("clubName", "your club");
				body = "<h2>Hello " + variables.getOrDefault("name", "Member") + ",</h2>"
						+ "<p>A new event has been created under " + variables.getOrDefault("clubName", "your club")
						+ ".</p>" + "<ul>" + "<li><b>Event:</b> " + variables.getOrDefault("eventTitle", "N/A")
						+ "</li>" + "<li><b>Date:</b> " + variables.getOrDefault("eventDate", "TBD") + "</li>"
						+ "<li><b>Location:</b> " + variables.getOrDefault("location", "TBD") + "</li>" + "</ul>"
						+ "<p>Don’t miss out!</p>";
				break;

			default:
				subject = "CampusConnect Notification";
				body = "<p>Hello " + variables.getOrDefault("name", "User") + ",</p>"
						+ "<p>You have a new notification from CampusConnect.</p>";
			}

			NotificationLog logEntry = new NotificationLog();
			logEntry.setTemplateId(null); // no template used in simple mode
			logEntry.setUserId(userId);
			logEntry.setToEmail(toEmail);
			logEntry.setSubject(subject);
			logEntry.setBody(body);

			NotificationLog savedLog = logRepository.save(logEntry);

			emailSenderService.sendEmailAsync(savedLog);
			log.info("✅ Email enqueued for {}", toEmail);

		} catch (Exception e) {
			log.error("❌ Failed to send notification: {}", e.getMessage(), e);
		}

		return CompletableFuture.completedFuture(null);
	}
}
