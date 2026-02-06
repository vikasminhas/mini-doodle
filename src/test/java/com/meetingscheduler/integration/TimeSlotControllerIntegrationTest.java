package com.meetingscheduler.integration;

import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.web.WebAppConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@WebAppConfiguration
@ActiveProfiles("test")
class TimeSlotControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CalendarRepository calendarRepository;

    private MockMvc mockMvc;
    private Long calendarId;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        userRepository.deleteAll();
        calendarRepository.deleteAll();

        // Create a test user with calendar
        User user = User.builder()
                .email("test@example.com")
                .name("Test User")
                .build();

        Calendar calendar = Calendar.builder()
                .user(user)
                .build();

        user.setCalendar(calendar);
        user = userRepository.save(user);
        calendarId = user.getCalendar().getId();
    }

    @Test
    void createTimeSlot_Success() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(2);

        String timeSlotJson = String.format("""
                {
                  \"startTime\": \"%s\",
                  \"endTime\": \"%s\"
                }
                """,
                startTime.format(DateTimeFormatter.ISO_DATE_TIME),
                endTime.format(DateTimeFormatter.ISO_DATE_TIME));

        mockMvc.perform(post("/api/v1/calendars/" + calendarId + "/time-slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(timeSlotJson))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.startTime").exists())
                .andExpect(jsonPath("$.endTime").exists())
                .andExpect(jsonPath("$.status").value("AVAILABLE"));
    }

    @Test
    void createTimeSlot_InvalidTimeRange_ReturnsBadRequest() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().plusHours(2);
        LocalDateTime endTime = LocalDateTime.now().plusHours(1);

        String timeSlotJson = String.format("""
                {
                  \"startTime\": \"%s\",
                  \"endTime\": \"%s\"
                }
                """,
                startTime.format(DateTimeFormatter.ISO_DATE_TIME),
                endTime.format(DateTimeFormatter.ISO_DATE_TIME));

        mockMvc.perform(post("/api/v1/calendars/" + calendarId + "/time-slots")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(timeSlotJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getAvailability_Success() throws Exception {
        LocalDateTime startTime = LocalDateTime.now().plusHours(1);
        LocalDateTime endTime = LocalDateTime.now().plusHours(3);

        String startTimeStr = startTime.format(DateTimeFormatter.ISO_DATE_TIME);
        String endTimeStr = endTime.format(DateTimeFormatter.ISO_DATE_TIME);

        mockMvc.perform(get("/api/v1/calendars/" + calendarId + "/time-slots/availability")
                        .param("startTime", startTimeStr)
                        .param("endTime", endTimeStr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.freeSlots").exists())
                .andExpect(jsonPath("$.busySlots").exists());
    }
}
