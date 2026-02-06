package com.meetingscheduler.service;

import com.meetingscheduler.domain.Meeting;
import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.dto.MeetingRequest;
import com.meetingscheduler.dto.MeetingResponse;
import com.meetingscheduler.exception.BusinessException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.repository.MeetingRepository;
import com.meetingscheduler.repository.TimeSlotRepository;
import com.meetingscheduler.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MeetingService {

    private final MeetingRepository meetingRepository;
    private final TimeSlotRepository timeSlotRepository;
    private final UserRepository userRepository;

    @CacheEvict(value = {"meetings", "timeSlots", "availability"}, allEntries = true)
    @Transactional
    public MeetingResponse createMeeting(MeetingRequest request) {

        TimeSlot timeSlot = timeSlotRepository.findById(request.getTimeSlotId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Time slot not found with id: " + request.getTimeSlotId()));

        if (timeSlot.getStatus() == TimeSlot.SlotStatus.BOOKED) {
            throw new BusinessException("Time slot is already booked");
        }

        if (timeSlot.getMeeting() != null) {
            throw new BusinessException("Time slot already has a meeting");
        }

        List<User> participants = request.getParticipantIds().stream()
                .map(id -> userRepository.findById(id)
                        .orElseThrow(() ->
                                new ResourceNotFoundException("User not found with id: " + id)))
                .collect(Collectors.toList());

        if (participants.isEmpty()) {
            throw new BusinessException("At least one participant is required");
        }

        Meeting meeting = Meeting.builder()
                .timeSlot(timeSlot)
                .title(request.getTitle())
                .description(request.getDescription())
                .participants(participants)
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .build();

        timeSlot.setStatus(TimeSlot.SlotStatus.BOOKED);
        timeSlot.setMeeting(meeting);

        meeting = meetingRepository.save(meeting);

        return MeetingResponse.from(meeting);
    }

    @Cacheable(value = "meetings", key = "#id")
    public MeetingResponse getMeetingById(Long id) {
        Meeting meeting = meetingRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Meeting not found with id: " + id));

        return MeetingResponse.from(meeting);
    }

    @Cacheable(value = "meetings", key = "'user_' + #userId")
    public List<MeetingResponse> getMeetingsByParticipant(
            Long userId,
            java.time.LocalDateTime startTime,
            java.time.LocalDateTime endTime) {

        List<Meeting> meetings =
                meetingRepository.findMeetingsByParticipantAndTimeRange(
                        userId, startTime, endTime);

        return meetings.stream()
                .map(MeetingResponse::from)
                .collect(Collectors.toList());
    }

    @CacheEvict(value = {"meetings", "timeSlots", "availability"}, allEntries = true)
    @Transactional
    public MeetingResponse updateMeeting(Long id, MeetingRequest request) {

        Meeting meeting = meetingRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Meeting not found with id: " + id));

        meeting.setTitle(request.getTitle());
        meeting.setDescription(request.getDescription());

        List<User> participants = request.getParticipantIds().stream()
                .map(participantId -> userRepository.findById(participantId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "User not found with id: " + participantId)))
                .collect(Collectors.toList());

        meeting.setParticipants(participants);
        meeting = meetingRepository.save(meeting);

        return MeetingResponse.from(meeting);
    }

    @CacheEvict(value = {"meetings", "timeSlots", "availability"}, allEntries = true)
    @Transactional
    public void deleteMeeting(Long id) {

        // Use pessimistic locking to prevent concurrent deletions
        Meeting meeting = meetingRepository.findByIdWithLock(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Meeting not found with id: " + id));

        TimeSlot timeSlot = meeting.getTimeSlot();
        timeSlot.setStatus(TimeSlot.SlotStatus.AVAILABLE);
        timeSlot.setMeeting(null);

        timeSlotRepository.save(timeSlot);
        meetingRepository.deleteById(id);
    }
}
