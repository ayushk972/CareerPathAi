package com.careerpath.student.choose.notification;

//import java.net.Authenticator.RequestorType;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.careerpath.student.choose.notification.dto.CreateNotificationRequest;
import com.careerpath.student.choose.notification.dto.NotificationResponse;
import com.careerpath.student.choose.user.User;
import com.careerpath.student.choose.user.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class NotificationService {

	private final NotificationRepository notificationRepository;
	private final UserRepository userRepository;
	
	//Get All notification for logged in user
	public List<NotificationResponse> getAllNotifications(String email) {
		
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		return notificationRepository
				.findByUserIdOrderByCreatedAtDesc(user.getId())
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}
	
	
	//Get only unread notification
	public List<NotificationResponse> getUnreadNotifications(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		return notificationRepository
				.findByUserIdAndIsReadFalseOrderByCreatedAtDesc(user.getId())
				.stream()
				.map(this::mapToResponse)
				.collect(Collectors.toList());
	}
	
	
	//Get unread count - for bell icon badge on dash board
	public long getUnreadCount(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		return notificationRepository.countByUserIdAndIsReadFalse(user.getId());
	}
	
	
	// Mark single notification as read
	public NotificationResponse markAsRead(Long notificationId, String email) {
		Notification notification = notificationRepository.findById(notificationId)
				.orElseThrow(() -> new RuntimeException("Notification not found"));
		
		//Security check - make sure this notification belong to logged in user
		if(!notification.getUser().getEmail().equals(email)) {
			throw new RuntimeException("Unauthorized");
		}
		
		notification.setRead(true);
		notificationRepository.save(notification);
		
		return mapToResponse(notification);
	}
	
	
	//Mark all notification as read
	public void markAllAsread(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		notificationRepository.markAllAsReadByUserId(user.getId());
	}
	
	//Create Notification - called by other 3 members services
	public void createnotification(CreateNotificationRequest request) {
		User user = userRepository.findById(request.getUserId())
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		Notification notification = new Notification();
		notification.setUser(user);
		notification.setTitle(request.getTitle());
		notification.setMessage(request.getMessage());
		notification.setType(request.getType());
		notification.setRead(false);
		
		notificationRepository.save(notification);
	}
	
	
	// ShortCut method - other service call this directly without building a request object
	public void createNotification(Integer userId, String title, String message, NotificationType type) {
		User user = userRepository.findById(userId)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		Notification notification = new Notification();
		notification.setUser(user);
		notification.setTitle(title);
		notification.setMessage(message);
		notification.setType(type);
		notification.setRead(false);
		
		notificationRepository.save(notification);
	
	}
	
	// Delete Single notification
	public void deleteNotification(Long notificcationId, String email) {
		Notification notification = notificationRepository.findById(notificcationId)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		if(!notification.getUser().getEmail().equals(email)) {
			throw new RuntimeException("Unauthorizated");
		}
		
		notificationRepository.delete(notification);
	}

	@org.springframework.transaction.annotation.Transactional
	public void deleteAllNotifications(String email) {
		User user = userRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		notificationRepository.deleteByUserId(user.getId());
	}
	
	//Map entity to response DTO
	private NotificationResponse mapToResponse(Notification notification) {
		NotificationResponse response = new NotificationResponse();
		response.setId(notification.getId());
		response.setTitle(notification.getTitle());
		response.setMessage(notification.getMessage());
		response.setRead(notification.isRead());
		response.setType(notification.getType());
		response.setCreatedAt(notification.getCreatedAt());
		
		return response;
		
	}
	
}



















