package com.pase.transport.controller;

import com.pase.transport.dto.Dtos.*;
import com.pase.transport.model.OrderStatus;
import com.pase.transport.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Transport orders management")
@SecurityRequirement(name = "bearerAuth")
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @Operation(summary = "Create a new order")
    public ResponseEntity<OrderResponse> create(@Valid @RequestBody OrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(request));
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Update order status with transition validation")
    public ResponseEntity<OrderResponse> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(orderService.updateStatus(id, request.status()));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderResponse> getById(@PathVariable UUID id) {
        return ResponseEntity.ok(orderService.getById(id));
    }

    @GetMapping
    @Operation(summary = "List orders with optional filters (status, date, origin, destination)")
    public ResponseEntity<List<OrderResponse>> list(
            @RequestParam(required = false) OrderStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String origin,
            @RequestParam(required = false) String destination) {
        return ResponseEntity.ok(orderService.listOrders(status, date, origin, destination));
    }

    @PostMapping("/{orderId}/assign/{driverId}")
    @Operation(summary = "Assign active driver to CREATED order")
    public ResponseEntity<OrderResponse> assignDriver(
            @PathVariable UUID orderId,
            @PathVariable UUID driverId) {
        return ResponseEntity.ok(orderService.assignDriver(orderId, driverId));
    }

    @PostMapping(value = "/{orderId}/assignment/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Attach PDF file to assignment")
    public ResponseEntity<OrderResponse> uploadPdf(
            @PathVariable UUID orderId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(orderService.attachPdf(orderId, file));
    }

    @PostMapping(value = "/{orderId}/assignment/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Attach PNG or JPG image to assignment")
    public ResponseEntity<OrderResponse> uploadImage(
            @PathVariable UUID orderId,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(orderService.attachImage(orderId, file));
    }
}
