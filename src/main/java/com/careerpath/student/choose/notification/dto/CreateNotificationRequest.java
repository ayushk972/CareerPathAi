package com.careerpath.student.choose.notification.dto;

import com.careerpath.student.choose.notification.NotificationType;

import lombok.Data;

@Data
public class CreateNotificationRequest {

	private Integer userId;
	private String title;
	private String message;
	private NotificationType type;
}
