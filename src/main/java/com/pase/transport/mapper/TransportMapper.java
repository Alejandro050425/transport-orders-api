package com.pase.transport.mapper;

import com.pase.transport.dto.Dtos.*;
import com.pase.transport.model.Driver;
import com.pase.transport.model.Order;
import org.springframework.stereotype.Component;

@Component
public class TransportMapper {

    public Driver toDriverEntity(DriverRequest req) {
        return Driver.builder()
                .name(req.name().trim())
                .licenseNumber(req.licenseNumber().trim())
                .active(req.active())
                .build();
    }

    public DriverResponse toDriverResponse(Driver driver) {
        if (driver == null) return null;
        return new DriverResponse(
                driver.getId(),
                driver.getName(),
                driver.getLicenseNumber(),
                driver.isActive()
        );
    }

    public OrderResponse toOrderResponse(Order order) {
        return new OrderResponse(
                order.getId(),
                order.getStatus(),
                order.getOrigin(),
                order.getDestination(),
                toDriverResponse(order.getDriver()),
                order.getPdfDocumentPath(),
                order.getImagePath(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
