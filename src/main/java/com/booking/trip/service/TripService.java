package com.booking.trip.service;

import com.booking.common.exception.ResourceNotFoundException;
import com.booking.common.exception.ValidationException;
import com.booking.trip.dto.CreateTripRequest;
import com.booking.trip.dto.TripResponse;
import com.booking.trip.dto.UpdateTripRequest;
import com.booking.trip.grpc.client.UserServiceGrpcClient;
import com.booking.trip.model.Trip;
import com.booking.trip.repository.TripRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TripService {

    private final TripRepository tripRepository;
    private final UserServiceGrpcClient userServiceGrpcClient;

    public TripResponse createTrip(CreateTripRequest request) {
        log.info("Creating trip for user: {}", request.getUserId());

        // Validate user exists via gRPC
        if (!userServiceGrpcClient.validateUser(request.getUserId())) {
            throw new ValidationException("Invalid user ID");
        }

        if (request.getEndDate().isBefore(request.getStartDate())) {
            throw new ValidationException("End date must be after start date");
        }

        Trip trip = new Trip();
        trip.setTripId(UUID.randomUUID().toString());
        trip.setUserId(request.getUserId());
        trip.setDestination(request.getDestination());
        trip.setStartDate(request.getStartDate());
        trip.setEndDate(request.getEndDate());
        trip.setDescription(request.getDescription());
        trip.setStatus(Trip.TripStatus.PLANNED);
        trip.setCreatedAt(LocalDateTime.now());
        trip.setUpdatedAt(LocalDateTime.now());

        Trip savedTrip = tripRepository.save(trip);
        log.info("Trip created successfully: {}", savedTrip.getTripId());

        return mapToResponse(savedTrip);
    }

    public TripResponse getTripById(String tripId) {
        log.info("Fetching trip by ID: {}", tripId);
        Trip trip = tripRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip", tripId));
        return mapToResponse(trip);
    }

    public List<TripResponse> getTripsByUserId(String userId) {
        log.info("Fetching trips for user: {}", userId);
        return tripRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TripResponse updateTrip(String tripId, UpdateTripRequest request) {
        log.info("Updating trip: {}", tripId);

        Trip trip = tripRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip", tripId));

        if (request.getDestination() != null) {
            trip.setDestination(request.getDestination());
        }
        if (request.getStartDate() != null) {
            trip.setStartDate(request.getStartDate());
        }
        if (request.getEndDate() != null) {
            trip.setEndDate(request.getEndDate());
        }
        if (request.getDescription() != null) {
            trip.setDescription(request.getDescription());
        }
        if (request.getStatus() != null) {
            trip.setStatus(request.getStatus());
        }

        trip.setUpdatedAt(LocalDateTime.now());

        Trip updatedTrip = tripRepository.save(trip);
        log.info("Trip updated successfully: {}", tripId);

        return mapToResponse(updatedTrip);
    }

    public void deleteTrip(String tripId) {
        log.info("Deleting trip: {}", tripId);
        Trip trip = tripRepository.findByTripId(tripId)
                .orElseThrow(() -> new ResourceNotFoundException("Trip", tripId));
        tripRepository.delete(trip);
        log.info("Trip deleted successfully: {}", tripId);
    }

    public boolean validateTrip(String tripId, String userId) {
        return tripRepository.findByTripId(tripId)
                .map(trip -> trip.getUserId().equals(userId))
                .orElse(false);
    }

    private TripResponse mapToResponse(Trip trip) {
        TripResponse response = new TripResponse();
        response.setTripId(trip.getTripId());
        response.setUserId(trip.getUserId());
        response.setDestination(trip.getDestination());
        response.setStartDate(trip.getStartDate());
        response.setEndDate(trip.getEndDate());
        response.setDescription(trip.getDescription());
        response.setStatus(trip.getStatus());
        response.setCreatedAt(trip.getCreatedAt());
        response.setUpdatedAt(trip.getUpdatedAt());
        return response;
    }
}
