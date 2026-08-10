package com.careerpath.student.choose.notification;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import jakarta.transaction.Transactional;

import java.util.List;


public interface NotificationRepository extends JpaRepository<Notification, Long> {
	
	// Get all notification for user - newest first
	List<Notification> findByUserIdOrderByCreatedAtDesc(Integer userId);
	
	// Get only unread notification
	List<Notification> findByUserIdAndIsReadFalseOrderByCreatedAtDesc(Integer integer);
	
	// Count unread notification - for the bell icon badge
	long countByUserIdAndIsReadFalse(Integer userId);
	
	//Mark all as read for a user
	@Modifying
	@Transactional
	@Query("UPDATE Notification n SET n.isRead = true WHERE n.user.id = :userId")
	void markAllAsReadByUserId(Integer userId);

	@Modifying
	@Transactional
	@Query("DELETE FROM Notification n WHERE n.user.id = :userId")
	void deleteByUserId(Integer userId);
}
