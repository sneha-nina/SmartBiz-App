package com.smartbiz.business.service;

import com.smartbiz.business.dto.BusinessResponse;
import com.smartbiz.business.entity.Business;
import com.smartbiz.business.repository.BusinessRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class BusinessService {

    private final BusinessRepository businessRepository;

    public BusinessService(BusinessRepository businessRepository) {
        this.businessRepository = businessRepository;
    }

    public BusinessResponse getBusiness(UUID businessId) {

        Business business = businessRepository.findById(businessId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Business not found"
                ));

        return new BusinessResponse(
                business.getId(),
                business.getName(),
                business.getCreatedAt()
        );
    }
}