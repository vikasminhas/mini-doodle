package com.meetingscheduler.controller;

import com.meetingscheduler.domain.TimeSlot;
import com.meetingscheduler.dto.AvailabilityResponse;
import com.meetingscheduler.dto.TimeSlotRequest;
import com.meetingscheduler.dto.TimeSlotResponse;
import com.meetingscheduler.service.TimeSlotService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/calendars/{calendarId}/time-slots")
@RequiredArgsConstructor
public class TimeSlotController {

    private final TimeSlotService timeSlotService;

    @PostMapping
    public ResponseEntity<TimeSlotResponse> createTimeSlot(
            @PathVariable Long calendarId,
            @Valid @RequestBody TimeSlotRequest request) {

        TimeSlotResponse response =
                timeSlotService.createTimeSlot(calendarId, request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TimeSlotResponse> getTimeSlotById(
            @PathVariable Long id) {

        TimeSlotResponse response =
                timeSlotService.getTimeSlotById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<TimeSlotResponse>> getTimeSlotsByCalendar(
            @PathVariable Long calendarId) {

        List<TimeSlotResponse> response =
                timeSlotService.getTimeSlotsByCalendar(calendarId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TimeSlotResponse> updateTimeSlot(
            @PathVariable Long id,
            @Valid @RequestBody TimeSlotRequest request) {

        TimeSlotResponse response =
                timeSlotService.updateTimeSlot(id, request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTimeSlot(
            @PathVariable Long id) {

        timeSlotService.deleteTimeSlot(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TimeSlotResponse> updateTimeSlotStatus(
            @PathVariable Long id,
            @RequestParam TimeSlot.SlotStatus status) {

        TimeSlotResponse response =
                timeSlotService.updateTimeSlotStatus(id, status);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/availability")
    public ResponseEntity<AvailabilityResponse> getAvailability(
            @PathVariable Long calendarId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime) {

        List<TimeSlotResponse> slots =
                timeSlotService.getAvailability(calendarId, startTime, endTime);

        List<TimeSlotResponse> freeSlots = slots.stream()
                .filter(s -> s.getStatus() == TimeSlot.SlotStatus.AVAILABLE)
                .toList();

        List<TimeSlotResponse> busySlots = slots.stream()
                .filter(s ->
                        s.getStatus() == TimeSlot.SlotStatus.BUSY ||
                                s.getStatus() == TimeSlot.SlotStatus.BOOKED)
                .toList();

        AvailabilityResponse response =
                AvailabilityResponse.builder()
                        .startTime(startTime)
                        .endTime(endTime)
                        .freeSlots(freeSlots)
                        .busySlots(busySlots)
                        .build();

        return ResponseEntity.ok(response);
    }
}
