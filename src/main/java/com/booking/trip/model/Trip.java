package com.booking.trip.model;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Document(collection = "trips")
public class Trip {

    @Id
    private String id;

    @Indexed(unique = true)
    private String tripId;

    @Indexed
    private String userId;

    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private TripStatus status;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public enum TripStatus {
        PLANNED, IN_PROGRESS, COMPLETED, CANCELLED
    }
}
