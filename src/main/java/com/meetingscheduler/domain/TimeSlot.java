package com.meetingscheduler.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "time_slots",
        indexes = {
                @Index(name = "idx_timeslot_calendar", columnList = "calendar_id"),
                @Index(name = "idx_timeslot_start_end", columnList = "start_time, end_time"),
                @Index(name = "idx_timeslot_status", columnList = "status")
        }
)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TimeSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "calendar_id", nullable = false)
    private Calendar calendar;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SlotStatus status = SlotStatus.AVAILABLE;

    @OneToOne(mappedBy = "timeSlot", cascade = CascadeType.ALL)
    private Meeting meeting;

    public enum SlotStatus {
        AVAILABLE,
        BUSY,
        BOOKED
    }
}

