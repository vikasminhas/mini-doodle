package com.meetingscheduler.service;

import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.dto.TimeSlotRequest;
import com.meetingscheduler.dto.TimeSlotResponse;
import com.meetingscheduler.exception.BusinessException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.TimeSlotRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TimeSlotServiceTest {

    @Mock
    private TimeSlotRepository timeSlotRepository;

    @Mock
    private CalendarRepository calendarRepository;

    @InjectMocks
    private TimeSlotService timeSlotService;

    private Calendar calendar;
    private TimeSlotRequest timeSlotRequest;
    private TimeSlot timeSlot;

    @BeforeEach
    void setUp() {

        User user = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .build();

        calendar = Calendar.builder()
                .id(1L)
                .user(user)
                .timeSlots(new ArrayList<>())
                .build();

        timeSlotRequest = new TimeSlotRequest();
        timeSlotRequest.setStartTime(LocalDateTime.now().plusHours(1));
        timeSlotRequest.setEndTime(LocalDateTime.now().plusHours(2));

        timeSlot = TimeSlot.builder()
                .id(1L)
                .calendar(calendar)
                .startTime(timeSlotRequest.getStartTime())
                .endTime(timeSlotRequest.getEndTime())
                .status(TimeSlot.SlotStatus.AVAILABLE)
                .build();
    }

    @Test
    void createTimeSlot_Success() {

        when(calendarRepository.findById(1L))
                .thenReturn(Optional.of(calendar));
        when(timeSlotRepository.existsByCalendarIdAndStartTimeAndEndTime(any(), any(), any()))
                .thenReturn(false);
        when(timeSlotRepository.findByCalendarId(any()))
                .thenReturn(new ArrayList<>());
        when(timeSlotRepository.save(any(TimeSlot.class)))
                .thenReturn(timeSlot);

        TimeSlotResponse response =
                timeSlotService.createTimeSlot(1L, timeSlotRequest);

        assertNotNull(response);
        assertEquals(timeSlot.getId(), response.getId());
        verify(timeSlotRepository, times(1)).save(any(TimeSlot.class));
    }

    @Test
    void createTimeSlot_CalendarNotFound_ThrowsException() {

        when(calendarRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> timeSlotService.createTimeSlot(1L, timeSlotRequest));
    }

    @Test
    void createTimeSlot_InvalidTimeRange_ThrowsException() {

        timeSlotRequest.setStartTime(LocalDateTime.now().plusHours(2));
        timeSlotRequest.setEndTime(LocalDateTime.now().plusHours(1));

        when(calendarRepository.findById(1L))
                .thenReturn(Optional.of(calendar));

        assertThrows(BusinessException.class,
                () -> timeSlotService.createTimeSlot(1L, timeSlotRequest));
    }

    @Test
    void updateTimeSlot_Success() {

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));
        when(timeSlotRepository.findByCalendarId(any()))
                .thenReturn(new ArrayList<>());
        when(timeSlotRepository.save(any(TimeSlot.class)))
                .thenReturn(timeSlot);

        TimeSlotResponse response =
                timeSlotService.updateTimeSlot(1L, timeSlotRequest);

        assertNotNull(response);
        verify(timeSlotRepository, times(1)).save(any(TimeSlot.class));
    }

    @Test
    void updateTimeSlot_Booked_ThrowsException() {

        timeSlot.setStatus(TimeSlot.SlotStatus.BOOKED);

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));

        assertThrows(BusinessException.class,
                () -> timeSlotService.updateTimeSlot(1L, timeSlotRequest));
    }

    @Test
    void deleteTimeSlot_Success() {

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));

        timeSlotService.deleteTimeSlot(1L);

        verify(timeSlotRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteTimeSlot_Booked_ThrowsException() {

        timeSlot.setStatus(TimeSlot.SlotStatus.BOOKED);

        when(timeSlotRepository.findById(1L))
                .thenReturn(Optional.of(timeSlot));

        assertThrows(BusinessException.class,
                () -> timeSlotService.deleteTimeSlot(1L));
    }
}
