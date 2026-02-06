package com.meetingscheduler.service;

import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.dto.UserRequest;
import com.meetingscheduler.dto.UserResponse;
import com.meetingscheduler.exception.BusinessException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private CalendarRepository calendarRepository;

    @InjectMocks
    private UserService userService;

    private UserRequest userRequest;
    private User user;
    private Calendar calendar;

    @BeforeEach
    void setUp() {
        userRequest = new UserRequest();
        userRequest.setEmail("test@example.com");
        userRequest.setName("Test User");

        calendar = Calendar.builder()
                .id(1L)
                .build();

        user = User.builder()
                .id(1L)
                .email("test@example.com")
                .name("Test User")
                .calendar(calendar)
                .build();

        calendar.setUser(user);
    }

    @Test
    void createUser_Success() {
        when(userRepository.existsByEmail(userRequest.getEmail()))
                .thenReturn(false);
        when(userRepository.save(any(User.class)))
                .thenReturn(user);

        UserResponse response = userService.createUser(userRequest);

        assertNotNull(response);
        assertEquals(userRequest.getEmail(), response.getEmail());
        assertEquals(userRequest.getName(), response.getName());

        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void createUser_EmailExists_ThrowsException() {
        when(userRepository.existsByEmail(userRequest.getEmail()))
                .thenReturn(true);

        assertThrows(BusinessException.class,
                () -> userService.createUser(userRequest));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void getUserById_Success() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        UserResponse response = userService.getUserById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        assertEquals(user.getEmail(), response.getEmail());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> userService.getUserById(1L));
    }
}
