package com.booking.trip.grpc.client;

import lombok.extern.slf4j.Slf4j;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class UserServiceGrpcClient {

    @GrpcClient("user-service")
    private UserServiceGrpc.UserServiceBlockingStub userServiceStub;

    public boolean validateUser(String userId) {
        try {
            log.info("Validating user via gRPC: {}", userId);
            ValidateUserRequest request = ValidateUserRequest.newBuilder()
                    .setUserId(userId)
                    .build();

            ValidateUserResponse response = userServiceStub.validateUser(request);
            log.info("User validation result: {}", response.getValid());
            return response.getValid();
        } catch (Exception e) {
            log.error("Error validating user via gRPC: {}", e.getMessage());
            return false;
        }
    }
}
