package com.meetingscheduler.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Optional;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MeetingServiceTest {

    @Mock
    private MeetingRepository meetingRepository;

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private MeetingService meetingService;

    private TimeSlot timeSlot;
    private MeetingRequest meetingRequest;
    private User participant;
    private Meeting meeting;

    @BeforeEach
    void setUp() {

        timeSlot = TimeSlot.builder()
                .id(1L)
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .status(TimeSlot.SlotStatus.AVAILABLE)
                .build();

        participant = User.builder()
                .id(1L)
                .email("participant@example.com")
                .name("Participant")
                .build();

        meetingRequest = new MeetingRequest();
        meetingRequest.setTimeSlotId(1L);
        meetingRequest.setTitle("Test Meeting");
        meetingRequest.setDescription("Test Description");
        meetingRequest.setParticipantIds(Arrays.asList(1L));

        meeting = Meeting.builder()
                .id(1L)
                .timeSlot(timeSlot)
                .title("Test Meeting")
                .description("Test Description")
                .participants(Arrays.asList(participant))
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .build();
    }

    @Test
    void createMeeting_Success() {

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(participant));
        when(meetingRepository.save(any(Meeting.class)))
                .thenReturn(meeting);

        MeetingResponse response =
                meetingService.createMeeting(meetingRequest);

        assertNotNull(response);
        assertEquals(meetingRequest.getTitle(), response.getTitle());

        verify(meetingRepository, times(1))
                .save(any(Meeting.class));
        verify(timeSlotRepository, times(1))
                .save(any(TimeSlot.class));
    }

    @Test
    void createMeeting_TimeSlotNotFound_ThrowsException() {

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> meetingService.createMeeting(meetingRequest));
    }

    @Test
    void createMeeting_TimeSlotAlreadyBooked_ThrowsException() {

        timeSlot.setStatus(TimeSlot.SlotStatus.BOOKED);

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));

        assertThrows(BusinessException.class,
                () -> meetingService.createMeeting(meetingRequest));
    }

    @Test
    void getMeetingById_Success() {

        when(meetingRepository.findById(1L))
                .thenReturn(Optional.of(meeting));

        MeetingResponse response =
                meetingService.getMeetingById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
    }

    @Test
    void deleteMeeting_Success() {

        when(meetingRepository.findById(1L))
                .thenReturn(Optional.of(meeting));
        when(timeSlotRepository.save(any(TimeSlot.class)))
                .thenReturn(timeSlot);

        meetingService.deleteMeeting(1L);

        verify(meetingRepository, times(1))
                .deleteById(1L);
        verify(timeSlotRepository, times(1))
                .save(any(TimeSlot.class));
    }
}
