package com.meetingscheduler.repository;

import com.meetingscheduler.domain.Meeting;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface MeetingRepository extends JpaRepository<Meeting, Long> {

    @Query("SELECT m from Meeting m JOIN m.participants p WHERE p.id = :userId " +
    "AND m.startTime >= :startTime AND m.endTime <= :endTime")
    List<Meeting> findMeetingsByParticipantAndTimeRange(
            @Param("userId") Long userId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT m from Meeting m WHERE m.id = :id")
    Optional<Meeting> findByIdWithLock(@Param("id") Long id);
}
