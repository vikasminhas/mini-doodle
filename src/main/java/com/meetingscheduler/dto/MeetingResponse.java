package com.meetingscheduler.dto;


import com.meetingscheduler.domain.Meeting;
import com.meetingscheduler.domain.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeetingResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Long timeSlotId;
    private List<Long> participants;

    public static MeetingResponse from(Meeting meeting){
        return MeetingResponse.builder()
                .id(meeting.getId())
                .title(meeting.getTitle())
                .description(meeting.getDescription())
                .startTime(meeting.getStartTime())
                .endTime(meeting.getEndTime())
                .timeSlotId(meeting.getTimeSlot().getId())
                .participants(meeting.getParticipants().stream().map(User::getId).toList()).build();
    }
}
