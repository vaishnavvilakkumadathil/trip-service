package com.booking.trip.grpc;

import com.booking.trip.model.Trip;
import com.booking.trip.repository.TripRepository;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.server.service.GrpcService;

import java.util.Optional;

@GrpcService
@RequiredArgsConstructor
@Slf4j
public class TripGrpcServiceImpl extends TripServiceGrpc.TripServiceImplBase {

    private final TripRepository tripRepository;

    @Override
    public void validateTrip(ValidateTripRequest request, StreamObserver<ValidateTripResponse> responseObserver) {
        log.info("gRPC ValidateTrip called for tripId: {}, userId: {}", request.getTripId(), request.getUserId());

        Optional<Trip> tripOpt = tripRepository.findByTripId(request.getTripId());

        ValidateTripResponse.Builder responseBuilder = ValidateTripResponse.newBuilder();

        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            boolean isValid = trip.getUserId().equals(request.getUserId());

            responseBuilder
                    .setValid(isValid)
                    .setDestination(trip.getDestination())
                    .setStartDate(trip.getStartDate().toString())
                    .setEndDate(trip.getEndDate().toString());

            log.info("Trip validation result: {}", isValid);
        } else {
            responseBuilder.setValid(false);
            log.warn("Trip not found: {}", request.getTripId());
        }

        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }

    @Override
    public void getTripById(GetTripByIdRequest request, StreamObserver<GetTripByIdResponse> responseObserver) {
        log.info("gRPC GetTripById called for tripId: {}", request.getTripId());

        Optional<Trip> tripOpt = tripRepository.findByTripId(request.getTripId());

        if (tripOpt.isPresent()) {
            Trip trip = tripOpt.get();
            GetTripByIdResponse response = GetTripByIdResponse.newBuilder()
                    .setTripId(trip.getTripId())
                    .setUserId(trip.getUserId())
                    .setDestination(trip.getDestination())
                    .setStartDate(trip.getStartDate().toString())
                    .setEndDate(trip.getEndDate().toString())
                    .setDescription(trip.getDescription() != null ? trip.getDescription() : "")
                    .setStatus(trip.getStatus().name())
                    .build();

            responseObserver.onNext(response);
            responseObserver.onCompleted();
            log.info("GetTripById successful: {}", request.getTripId());
        } else {
            log.error("Trip not found: {}", request.getTripId());
            responseObserver.onError(new RuntimeException("Trip not found: " + request.getTripId()));
        }
    }
}
