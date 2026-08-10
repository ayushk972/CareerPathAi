package com.careerpath.student.choose.roadmap.repo;

import com.careerpath.student.choose.roadmap.entity.TopicStatus;
import com.careerpath.student.choose.roadmap.entity.UserTopicProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserTopicProgressRepository extends JpaRepository<UserTopicProgress, Long> {
    Optional<UserTopicProgress> findByUserIdAndTopicId(Integer userId, Long topicId);
    List<UserTopicProgress> findByUserId(Integer userId);
    List<UserTopicProgress> findByUserIdAndStatus(Integer userId, TopicStatus status);

    @Query("SELECT COUNT(utp) FROM UserTopicProgress utp WHERE utp.userId = :userId AND utp.status = 'COMPLETED' AND utp.topic.stage.careerTrack.id = :trackId")
    long countCompletedByUserIdAndTrackId(@Param("userId") Integer userId, @Param("trackId") Long trackId);

    @Query("SELECT COUNT(utp) FROM UserTopicProgress utp WHERE utp.userId = :userId AND utp.status = 'COMPLETED' AND utp.topic.stage.id = :stageId")
    long countCompletedByUserIdAndStageId(@Param("userId") Integer userId, @Param("stageId") Long stageId);

    @Query("SELECT utp FROM UserTopicProgress utp WHERE utp.userId = :userId AND utp.topic.stage.careerTrack.id = :trackId ORDER BY utp.topic.stage.stageOrder ASC, utp.topic.displayOrder ASC")
    List<UserTopicProgress> findByUserIdAndTrackId(@Param("userId") Integer userId, @Param("trackId") Long trackId);

    void deleteByUserId(Integer userId);
}
