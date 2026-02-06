package com.meetingscheduler.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class MeetingRequest {
    @NotNull(message = "Time Slot Id is required")
    private Long timeSlotId;

    @NotNull(message = "Title is required")
    private String title;


    private String description;

    @NotNull(message = "Participant is required")
    private List<Long> participantIds;
}
