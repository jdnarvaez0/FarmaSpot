package com.farmacia.pharmacy.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "shifts", uniqueConstraints = {
        @UniqueConstraint(columnNames = { "pharmacy_id", "shift_date" })
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pharmacy_id", nullable = false)
    private Pharmacy pharmacy;

    @Column(name = "shift_date", nullable = false)
    private LocalDate shiftDate;

    @Column(name = "start_time")
    @Builder.Default
    private LocalTime startTime = LocalTime.of(8, 30);

    @Column(name = "end_time")
    @Builder.Default
    private LocalTime endTime = LocalTime.of(8, 30);

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ShiftStatus status = ShiftStatus.SCHEDULED;

    private String source;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public enum ShiftStatus {
        SCHEDULED,
        ACTIVE,
        COMPLETED,
        CANCELLED
    }
}
