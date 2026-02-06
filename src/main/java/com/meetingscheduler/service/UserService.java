package com.meetingscheduler.service;

import com.meetingscheduler.domain.Calendar;
import com.meetingscheduler.domain.User;
import com.meetingscheduler.dto.UserRequest;
import com.meetingscheduler.dto.UserResponse;
import com.meetingscheduler.exception.BusinessException;
import com.meetingscheduler.exception.ResourceNotFoundException;
import com.meetingscheduler.repository.CalendarRepository;
import com.meetingscheduler.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final CalendarRepository calendarRepository;

    // ================= CREATE USER =================
    @Transactional
    public UserResponse createUser(UserRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(
                    "User with email " + request.getEmail() + " already exists"
            );
        }

        User user = User.builder()
                .email(request.getEmail())
                .name(request.getName())
                .build();

        Calendar calendar = Calendar.builder()
                .user(user)
                .build();

        user.setCalendar(calendar);
        user = userRepository.save(user);

        return toResponse(user);
    }

    // ================= UPDATE USER =================
    @CacheEvict(value = "users", allEntries = true)
    @Transactional
    public UserResponse updateUser(Long id, UserRequest request) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id)
                );

        if (!user.getEmail().equals(request.getEmail())
                && userRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException(
                    "User with email " + request.getEmail() + " already exists"
            );
        }

        user.setEmail(request.getEmail());
        user.setName(request.getName());

        user = userRepository.save(user);
        return toResponse(user);
    }

    // ================= DELETE USER =================
    @CacheEvict(value = "users", allEntries = true)
    @Transactional
    public void deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        userRepository.deleteById(id);
    }

    // ================= GET USER BY ID =================
    @Cacheable(value = "users", key = "#id")
    public UserResponse getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with id: " + id)
                );

        return toResponse(user);
    }

    // ================= GET USER BY EMAIL =================
    @Cacheable(value = "users", key = "#email")
    public UserResponse getUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found with email: " + email)
                );

        return toResponse(user);
    }

    // ================= GET CALENDAR ID BY USER ID =================
    @Cacheable(value = "calendars", key = "#userId")
    public Long getCalendarIdByUserId(Long userId) {

        Calendar calendar = calendarRepository.findByUserId(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Calendar not found for user id: " + userId
                        )
                );

        return calendar.getId();
    }

    // ================= MAPPER =================
    private UserResponse toResponse(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .name(user.getName())
                .calendarId(
                        user.getCalendar() != null
                                ? user.getCalendar().getId()
                                : null
                )
                .build();
    }
}
