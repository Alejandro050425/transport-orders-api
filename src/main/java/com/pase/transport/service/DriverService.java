package com.pase.transport.service;

import com.pase.transport.dto.Dtos.*;
import com.pase.transport.exception.BusinessException;
import com.pase.transport.mapper.TransportMapper;
import com.pase.transport.model.Driver;
import com.pase.transport.repository.DriverRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class DriverService {

    private final DriverRepository driverRepository;
    private final TransportMapper mapper;

    @Transactional
    public DriverResponse createDriver(DriverRequest request) {
        if (driverRepository.existsByLicenseNumber(request.licenseNumber().trim())) {
            throw new BusinessException("License number already registered: " + request.licenseNumber());
        }
        Driver saved = driverRepository.save(mapper.toDriverEntity(request));
        log.info("Created driver {} with license {}", saved.getId(), saved.getLicenseNumber());
        return mapper.toDriverResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<DriverResponse> listActiveDrivers() {
        return driverRepository.findByActiveTrue().stream()
                .map(mapper::toDriverResponse)
                .toList();
    }
}
