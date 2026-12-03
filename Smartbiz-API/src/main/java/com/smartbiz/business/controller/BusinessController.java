package com.smartbiz.business.controller;

import com.smartbiz.business.dto.BusinessResponse;
import com.smartbiz.business.service.BusinessService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/businesses")
public class BusinessController {

    private final BusinessService businessService;

    public BusinessController(BusinessService businessService) {
        this.businessService = businessService;
    }

    @GetMapping("/{businessId}")
    @PreAuthorize(
            "@businessAuthorization.hasPermission(#businessId, 'BUSINESS_VIEW')"
    )
    public BusinessResponse getBusiness(
            @PathVariable UUID businessId
    ) {
        return businessService.getBusiness(businessId);
    }
}