package com.pase.transport.service;

import com.pase.transport.dto.Dtos.*;
import com.pase.transport.exception.*;
import com.pase.transport.mapper.TransportMapper;
import com.pase.transport.model.*;
import com.pase.transport.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final DriverRepository driverRepository;
    private final FileStorageService fileStorageService;
    private final TransportMapper mapper;

    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        Order order = Order.builder()
                .status(OrderStatus.CREATED)
                .origin(request.origin().trim())
                .destination(request.destination().trim())
                .build();
        Order saved = orderRepository.save(order);
        log.info("Created order {}", saved.getId());
        return mapper.toOrderResponse(saved);
    }

    @Transactional
    public OrderResponse updateStatus(UUID orderId, OrderStatus targetStatus) {
        Order order = getOrderEntity(orderId);
        if (!order.getStatus().canTransitionTo(targetStatus)) {
            throw new BusinessException(
                    String.format("Invalid transition from %s to %s", order.getStatus(), targetStatus)
            );
        }
        order.setStatus(targetStatus);
        Order saved = orderRepository.save(order);
        log.info("Order {} transitioned to {}", orderId, targetStatus);
        return mapper.toOrderResponse(saved);
    }

    @Transactional(readOnly = true)
    public OrderResponse getById(UUID orderId) {
        return mapper.toOrderResponse(getOrderEntity(orderId));
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listOrders(OrderStatus status, LocalDate date, String origin, String destination) {
        Specification<Order> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (date != null) {
                predicates.add(cb.between(
                        root.get("createdAt"),
                        date.atStartOfDay(),
                        date.atTime(LocalTime.MAX)
                ));
            }
            if (origin != null && !origin.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("origin")), "%" + origin.trim().toLowerCase() + "%"));
            }
            if (destination != null && !destination.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("destination")), "%" + destination.trim().toLowerCase() + "%"));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
        return orderRepository.findAll(spec).stream()
                .map(mapper::toOrderResponse)
                .toList();
    }

    @Transactional
    public OrderResponse assignDriver(UUID orderId, UUID driverId) {
        Order order = getOrderEntity(orderId);
        if (order.getStatus() != OrderStatus.CREATED) {
            throw new BusinessException("Order must be in CREATED status to assign a driver");
        }
        Driver driver = driverRepository.findById(driverId)
                .orElseThrow(() -> new ResourceNotFoundException("Driver not found: " + driverId));
        if (!driver.isActive()) {
            throw new BusinessException("Driver is not active: " + driverId);
        }
        order.setDriver(driver);
        Order saved = orderRepository.save(order);
        log.info("Assigned driver {} to order {}", driverId, orderId);
        return mapper.toOrderResponse(saved);
    }

    @Transactional
    public OrderResponse attachPdf(UUID orderId, MultipartFile file) {
        Order order = getOrderEntity(orderId);
        ensureAssigned(order);
        order.setPdfDocumentPath(fileStorageService.storePdf(file));
        return mapper.toOrderResponse(orderRepository.save(order));
    }

    @Transactional
    public OrderResponse attachImage(UUID orderId, MultipartFile file) {
        Order order = getOrderEntity(orderId);
        ensureAssigned(order);
        order.setImagePath(fileStorageService.storeImage(file));
        return mapper.toOrderResponse(orderRepository.save(order));
    }

    private void ensureAssigned(Order order) {
        if (order.getDriver() == null) {
            throw new BusinessException("Cannot attach file before assigning a driver to the order");
        }
    }

    private Order getOrderEntity(UUID orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }
}
