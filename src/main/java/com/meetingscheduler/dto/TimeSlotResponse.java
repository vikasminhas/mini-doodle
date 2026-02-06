package com.meetingscheduler.dto;

import com.meetingscheduler.domain.Meeting;
import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.domain.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlotResponse {

    private Long id;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private TimeSlot.SlotStatus status;
    private Long calendarId;

    public static TimeSlotResponse from(TimeSlot timeSlot){
        return TimeSlotResponse.builder()
                .id(timeSlot.getId())
                .startTime(timeSlot.getStartTime())
                .endTime(timeSlot.getEndTime())
                .status(timeSlot.getStatus())
                .calendarId(timeSlot.getCalendar().getId())
                .build();
    }
}
