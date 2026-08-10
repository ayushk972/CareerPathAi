package com.careerpath.student.choose.notification;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.careerpath.student.choose.notification.dto.NotificationResponse;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class NotificationController {

	private final NotificationService notificationService;
	
	//Get all notifications
	@GetMapping
	public ResponseEntity<?> getAllNotifications() {
		try {
			String email = getLoggedInEmail();
			List<NotificationResponse> notifications = notificationService.getAllNotifications(email);
			return ResponseEntity.ok(notifications);
		} catch (Exception e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	// Get only unread notifications
	@GetMapping("/unread")
	public ResponseEntity<?> getUnreadNotifications() {
		try {
			String email = getLoggedInEmail();
			List<NotificationResponse> notifications = notificationService.getUnreadNotifications(email);
			return ResponseEntity.ok(notifications);
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	//get unread count - for bell badge on dashboard
	@GetMapping("/unread/count")
	public ResponseEntity<?> getUnreadCount() {
		try {
			String email = getLoggedInEmail();
			long count = notificationService.getUnreadCount(email);
			return ResponseEntity.ok(Map.of("unreadCount", count));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	// Mark single notification as read
	@PutMapping("/{id}/read")
	public ResponseEntity<?> markAsread(@PathVariable Long id) {
		try {
			String email = getLoggedInEmail();
			NotificationResponse response = notificationService.markAsRead(id, email);
			return ResponseEntity.ok(response);
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	// mark All as read
	@PutMapping("/read-all")
	public ResponseEntity<?> markAllAsRead() {
		try {
			String email = getLoggedInEmail();
			notificationService.markAllAsread(email);
			return ResponseEntity.ok(
					Map.of("message", "All notifications marks as read"));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	//Delete all notifications
	@DeleteMapping("/all")
	public ResponseEntity<?> deleteAllNotifications() {
		try {
			String email = getLoggedInEmail();
			notificationService.deleteAllNotifications(email);
			return ResponseEntity.ok(Map.of("message", "All notifications deleted successfully"));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}

	//Delete single notification
	@DeleteMapping("/{id}")
	public ResponseEntity<?> deleteNotification(@PathVariable Long id) {
		try {
			String email = getLoggedInEmail();
			notificationService.deleteNotification(id, email);
			return ResponseEntity.ok(
					Map.of("message", "Notification deleted"));
		} catch (RuntimeException e) {
			return ResponseEntity.badRequest()
					.body(Map.of("error", e.getMessage()));
		}
	}
	
	
	
	private String getLoggedInEmail() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		return auth.getName();
	}
}
