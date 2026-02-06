package com.meetingscheduler.integration;


import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.TimeSlotRepository;
import com.meetingscheduler.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
class MeetingControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    @Autowired
    private TimeSlotRepository timeSlotRepository;

    private MockMvc mockMvc;
    private Long timeSlotId;
    private Long participantId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .webAppContextSetup(webApplicationContext)
                .build();

        userRepository.deleteAll();
        calendarRepository.deleteAll();
        timeSlotRepository.deleteAll();

        // Create test user (organizer)
        User user = User.builder()
                .email("organizer@example.com")
                .name("Organizer")
                .build();

        Calendar calendar = Calendar.builder()
                .user(user)
                .build();

        user.setCalendar(calendar);
        user = userRepository.save(user);

        // Create participant
        User participant = User.builder()
                .email("participant@example.com")
                .name("Participant")
                .build();

        Calendar participantCalendar = Calendar.builder()
                .user(participant)
                .build();

        participant.setCalendar(participantCalendar);
        participant = userRepository.save(participant);
        participantId = participant.getId();

        // Create time slot
        TimeSlot timeSlot = TimeSlot.builder()
                .calendar(calendar)
                .startTime(LocalDateTime.now().plusHours(1))
                .endTime(LocalDateTime.now().plusHours(2))
                .status(TimeSlot.SlotStatus.AVAILABLE)
                .build();

        timeSlot = timeSlotRepository.save(timeSlot);
        timeSlotId = timeSlot.getId();
    }

    @Test
    void createMeeting_Success() throws Exception {
        String meetingJson = String.format("""
                {
                  "timeSlotId": %d,
                  "title": "Test Meeting",
                  "description": "Test Description",
                  "participantIds": [%d]
                }
                """, timeSlotId, participantId);

        mockMvc.perform(post("/api/v1/meetings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(meetingJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Test Meeting"))
                .andExpect(jsonPath("$.participantIds").isArray());
    }

    @Test
    void createMeeting_TimeSlotNotFound_ReturnsNotFound() throws Exception {
        String meetingJson = String.format("""
                {
                  "timeSlotId": 999,
                  "title": "Test Meeting",
                  "description": "Test Description",
                  "participantIds": [%d]
                }
                """, participantId);

        mockMvc.perform(post("/api/v1/meetings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(meetingJson))
                .andExpect(status().isNotFound());
    }
}
