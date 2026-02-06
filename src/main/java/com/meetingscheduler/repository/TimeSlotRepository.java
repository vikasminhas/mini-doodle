package com.meetingscheduler.repository;

import com.meetingscheduler.domain.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {

    // Find all slots for a calendar
    List<TimeSlot> findByCalendarId(Long calendarId);

    // Fetch a slot with pessimistic write lock
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT ts FROM TimeSlot ts WHERE ts.id = :id")
    Optional<TimeSlot> findByIdWithLock(@Param("id") Long id);

    // Find slots for a calendar within a time range
    @Query("""
           SELECT ts FROM TimeSlot ts
           WHERE ts.calendar.id = :calendarId
           AND ts.startTime >= :startTime
           AND ts.endTime <= :endTime
           """)
    List<TimeSlot> findByCalendarIdAndTimeRange(
            @Param("calendarId") Long calendarId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Find slots by calendar, status, and time range
    @Query("""
           SELECT ts FROM TimeSlot ts
           WHERE ts.calendar.id = :calendarId
           AND ts.status = :status
           AND ts.startTime >= :startTime
           AND ts.endTime <= :endTime
           """)
    List<TimeSlot> findByCalendarIdAndStatusAndTimeRange(
            @Param("calendarId") Long calendarId,
            @Param("status") TimeSlot.SlotStatus status,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Find slots for multiple calendars within a time range
    @Query("""
           SELECT ts FROM TimeSlot ts
           WHERE ts.calendar.id IN :calendarIds
           AND ts.startTime >= :startTime
           AND ts.endTime <= :endTime
           """)
    List<TimeSlot> findByCalendarIdsAndTimeRange(
            @Param("calendarIds") List<Long> calendarIds,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime
    );

    // Check if a slot already exists for the same time range
    boolean existsByCalendarIdAndStartTimeAndEndTime(
            Long calendarId,
            LocalDateTime startTime,
            LocalDateTime endTime
    );
}

