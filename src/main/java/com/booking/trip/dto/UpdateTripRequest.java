package com.booking.trip.dto;

import com.booking.trip.model.Trip;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateTripRequest {
    private String destination;
    private LocalDate startDate;
    private LocalDate endDate;
    private String description;
    private Trip.TripStatus status;
}
