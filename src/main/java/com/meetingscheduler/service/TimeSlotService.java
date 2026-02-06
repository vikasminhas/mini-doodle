package com.meetingscheduler.service;

import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.dto.TimeSlotRequest;
import com.meetingscheduler.dto.TimeSlotResponse;
import com.meetingscheduler.exception.BusinessException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.TimeSlotRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TimeSlotService {

    private final TimeSlotRepository timeSlotRepository;
    private final CalendarRepository calendarRepository;

    /* ---------------- CREATE TIME SLOT ---------------- */

    @CacheEvict(value = {"timeSlots", "availability"}, allEntries = true)
    @Transactional
    public TimeSlotResponse createTimeSlot(Long calendarId, TimeSlotRequest request) {

        Calendar calendar = calendarRepository.findById(calendarId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Calendar not found with id: " + calendarId));

        validateTimeSlot(request.getStartTime(), request.getEndTime());

        if (timeSlotRepository.existsByCalendarIdAndStartTimeAndEndTime(
                calendarId,
                request.getStartTime(),
                request.getEndTime())) {
            throw new BusinessException("Time slot already exists for this time range");
        }

        if (hasOverlappingSlots(calendarId, request.getStartTime(), request.getEndTime())) {
            throw new BusinessException("Time slot overlaps with existing slot");
        }

        TimeSlot timeSlot = TimeSlot.builder()
                .calendar(calendar)
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(TimeSlot.SlotStatus.AVAILABLE)
                .build();

        timeSlot = timeSlotRepository.save(timeSlot);
        return TimeSlotResponse.from(timeSlot);
    }

    /* ---------------- GET BY ID ---------------- */

    @Cacheable(value = "timeSlots", key = "#id")
    public TimeSlotResponse getTimeSlotById(Long id) {

        TimeSlot timeSlot = timeSlotRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Time slot not found with id: " + id));

        return TimeSlotResponse.from(timeSlot);
    }

    /* ---------------- GET BY CALENDAR ---------------- */

    @Cacheable(value = "timeSlots", key = "'calendar_' + #calendarId")
    public List<TimeSlotResponse> getTimeSlotsByCalendar(Long calendarId) {

        List<TimeSlot> timeSlots = timeSlotRepository.findByCalendarId(calendarId);

        return timeSlots.stream()
                .map(TimeSlotResponse::from)
                .collect(Collectors.toList());
    }

    /* ---------------- UPDATE TIME SLOT ---------------- */

    @CacheEvict(value = {"timeSlots", "availability"}, allEntries = true)
    @Transactional
    public TimeSlotResponse updateTimeSlot(Long id, TimeSlotRequest request) {

        TimeSlot timeSlot = timeSlotRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Time slot not found with id: " + id));

        if (timeSlot.getStatus() == TimeSlot.SlotStatus.BOOKED) {
            throw new BusinessException("Cannot update a booked time slot");
        }

        validateTimeSlot(request.getStartTime(), request.getEndTime());

        Long calendarId = timeSlot.getCalendar().getId();

        if (hasOverlappingSlots(calendarId, request.getStartTime(), request.getEndTime(), id)) {
            throw new BusinessException("Time slot overlaps with existing slot");
        }

        timeSlot.setStartTime(request.getStartTime());
        timeSlot.setEndTime(request.getEndTime());

        timeSlot = timeSlotRepository.save(timeSlot);
        return TimeSlotResponse.from(timeSlot);
    }

    /* ---------------- UPDATE STATUS ---------------- */

    @CacheEvict(value = {"timeSlots", "availability"}, allEntries = true)
    @Transactional
    public TimeSlotResponse updateTimeSlotStatus(Long id, TimeSlot.SlotStatus status) {

        TimeSlot timeSlot = timeSlotRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Time slot not found with id: " + id));

        if (status == TimeSlot.SlotStatus.BOOKED && timeSlot.getMeeting() == null) {
            throw new BusinessException("Cannot mark slot as booked without a meeting");
        }

        timeSlot.setStatus(status);
        timeSlot = timeSlotRepository.save(timeSlot);

        return TimeSlotResponse.from(timeSlot);
    }

    /* ---------------- DELETE TIME SLOT ---------------- */

    @CacheEvict(value = {"timeSlots", "availability"}, allEntries = true)
    @Transactional
    public void deleteTimeSlot(Long id) {

        TimeSlot timeSlot = timeSlotRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Time slot not found with id: " + id));

        if (timeSlot.getStatus() == TimeSlot.SlotStatus.BOOKED) {
            throw new BusinessException("Cannot delete a booked time slot");
        }

        timeSlotRepository.deleteById(id);
    }

    /* ---------------- AVAILABILITY ---------------- */

    @Cacheable(
            value = "availability",
            key = "#calendarId + '_' + #startTime + '_' + #endTime"
    )
    public List<TimeSlotResponse> getAvailability(
            Long calendarId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        List<TimeSlot> timeSlots =
                timeSlotRepository.findByCalendarIdAndTimeRange(calendarId, startTime, endTime);

        return timeSlots.stream()
                .map(TimeSlotResponse::from)
                .collect(Collectors.toList());
    }

    /* ---------------- VALIDATION ---------------- */

    private void validateTimeSlot(LocalDateTime startTime, LocalDateTime endTime) {

        if (startTime.isAfter(endTime)) {
            throw new BusinessException("Start time must be before end time");
        }

        if (startTime.isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot create time slot in the past");
        }
    }

    /* ---------------- OVERLAP CHECK ---------------- */

    private boolean hasOverlappingSlots(
            Long calendarId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        return hasOverlappingSlots(calendarId,startTime, endTime, null);
    }

    private boolean hasOverlappingSlots(
            Long calendarId,
            LocalDateTime startTime,
            LocalDateTime endTime,
            Long excludeId) {

        List<TimeSlot> existingSlots = timeSlotRepository.findByCalendarId(calendarId);
        return existingSlots.stream()
                .filter(slot -> excludeId == null || !slot.getId().equals(excludeId))
                .anyMatch(slot -> isOverlapping(slot.getStartTime(), slot.getEndTime(),startTime, endTime));
    }

    private boolean isOverlapping(
            LocalDateTime start1,
            LocalDateTime end1,LocalDateTime start2,
            LocalDateTime end2) {

        return start1.isBefore(end2) && start2.isBefore(end1);
    }
}
