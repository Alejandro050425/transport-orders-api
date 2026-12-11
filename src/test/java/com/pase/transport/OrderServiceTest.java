package com.pase.transport;

import com.pase.transport.dto.Dtos.*;
import com.pase.transport.exception.BusinessException;
import com.pase.transport.exception.ResourceNotFoundException;
import com.pase.transport.mapper.TransportMapper;
import com.pase.transport.model.*;
import com.pase.transport.repository.DriverRepository;
import com.pase.transport.repository.OrderRepository;
import com.pase.transport.service.FileStorageService;
import com.pase.transport.service.OrderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private DriverRepository driverRepository;

    @Mock
    private FileStorageService fileStorageService;

    @Spy
    private TransportMapper mapper = new TransportMapper();

    @InjectMocks
    private OrderService orderService;

    private UUID orderId;
    private UUID driverId;
    private Order sampleOrder;
    private Driver activeDriver;

    @BeforeEach
    void setUp() {
        orderId = UUID.randomUUID();
        driverId = UUID.randomUUID();

        activeDriver = Driver.builder()
                .id(driverId)
                .name("Carlos Lopez")
                .licenseNumber("LIC-9988")
                .active(true)
                .build();

        sampleOrder = Order.builder()
                .id(orderId)
                .status(OrderStatus.CREATED)
                .origin("Polanco, CDMX")
                .destination("Queretaro, QRO")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
    }

    @Test
    void createOrder_shouldSetCreatedStatus() {
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> {
            Order o = inv.getArgument(0);
            o.setId(orderId);
            return o;
        });

        OrderResponse res = orderService.createOrder(new OrderRequest("CDMX", "MTY"));
        assertEquals(OrderStatus.CREATED, res.status());
        assertEquals("CDMX", res.origin());
        verify(orderRepository, times(1)).save(any(Order.class));
    }

    @Test
    void updateStatus_validTransition_shouldSucceed() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse res = orderService.updateStatus(orderId, OrderStatus.IN_TRANSIT);
        assertEquals(OrderStatus.IN_TRANSIT, res.status());
    }

    @Test
    void updateStatus_invalidTransition_shouldThrowBusinessException() {
        sampleOrder.setStatus(OrderStatus.DELIVERED);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

        assertThrows(BusinessException.class,
                () -> orderService.updateStatus(orderId, OrderStatus.IN_TRANSIT));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void assignDriver_activeDriverAndCreatedOrder_shouldSucceed() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(driverRepository.findById(driverId)).thenReturn(Optional.of(activeDriver));
        when(orderRepository.save(any(Order.class))).thenAnswer(inv -> inv.getArgument(0));

        OrderResponse res = orderService.assignDriver(orderId, driverId);
        assertNotNull(res.driver());
        assertEquals(driverId, res.driver().id());
    }

    @Test
    void assignDriver_inactiveDriver_shouldThrowBusinessException() {
        activeDriver.setActive(false);
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));
        when(driverRepository.findById(driverId)).thenReturn(Optional.of(activeDriver));

        assertThrows(BusinessException.class,
                () -> orderService.assignDriver(orderId, driverId));
    }

    @Test
    void getById_nonExistent_shouldThrowNotFound() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> orderService.getById(orderId));
    }

    @Test
    void attachPdf_withoutAssignedDriver_shouldThrowBusinessException() {
        MockMultipartFile pdf = new MockMultipartFile(
                "file", "manifest.pdf", "application/pdf", "%PDF-1.4".getBytes());
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(sampleOrder));

        assertThrows(BusinessException.class, () -> orderService.attachPdf(orderId, pdf));
        verifyNoInteractions(fileStorageService);
    }
}
