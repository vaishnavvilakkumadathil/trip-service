package com.booking.trip.dto;

import com.booking.trip.model.Trip;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class TripResponse {
    private String tripId;
    private String userId;
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private Trip.TripStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
