package com.meetingscheduler.dto;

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
public class AvailabilityResponse {

    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private List<TimeSlotResponse> freeSlots;
    private List<TimeSlotResponse> busySlots;

}
