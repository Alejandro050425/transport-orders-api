package com.pase.transport.dto;

import com.pase.transport.model.OrderStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import java.util.UUID;

public class Dtos {
    public record AuthRequest(
        @NotBlank String username,
        @NotBlank String password
    ) {}

    public record AuthResponse(String token, String type) {}

    public record OrderRequest(
        @NotBlank(message = "Origin is required") String origin,
        @NotBlank(message = "Destination is required") String destination
    ) {}

    public record UpdateStatusRequest(
        @NotNull(message = "Status is required") OrderStatus status
    ) {}

    public record DriverRequest(
        @NotBlank(message = "Name is required") String name,
        @NotBlank(message = "License number is required") String licenseNumber,
        @NotNull(message = "Active status is required") Boolean active
    ) {}

    public record DriverResponse(
        UUID id,
        String name,
        String licenseNumber,
        boolean active
    ) {}

    public record OrderResponse(
        UUID id,
        OrderStatus status,
        String origin,
        String destination,
        DriverResponse driver,
        String pdfDocumentPath,
        String imagePath,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
    ) {}
}
