package com.booking.trip.repository;

import com.booking.trip.model.Trip;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TripRepository extends MongoRepository<Trip, String> {
    Optional<Trip> findByTripId(String tripId);
    List<Trip> findByUserId(String userId);
    List<Trip> findByUserIdAndStatus(String userId, Trip.TripStatus status);
}
