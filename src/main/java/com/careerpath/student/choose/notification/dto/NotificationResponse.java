package com.careerpath.student.choose.notification.dto;

import java.time.LocalDateTime;

import com.careerpath.student.choose.notification.NotificationType;

import lombok.Data;

@Data
public class NotificationResponse {

	private Long id;
	private String title;
	private String message;
	private boolean isRead;
	private NotificationType type;
	private LocalDateTime createdAt;
}
