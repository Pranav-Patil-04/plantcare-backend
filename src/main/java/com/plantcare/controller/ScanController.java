package com.plantcare.controller;

import com.plantcare.dto.ScanResponse;
import com.plantcare.exception.ApiException;
import com.plantcare.service.ScanRateLimiter;
import com.plantcare.service.ScanService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api")
public class ScanController {
    private final ScanService scans;
    private final ScanRateLimiter limiter;

    public ScanController(ScanService scans, ScanRateLimiter limiter) {
        this.scans = scans;
        this.limiter = limiter;
    }

    /** multipart/form-data with a "photo" file - exactly what public/js/scan.js already sends. */
    @PostMapping(value = "/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ScanResponse scan(@RequestPart("photo") MultipartFile photo, HttpServletRequest request) {
        if (!limiter.tryAcquire(request.getRemoteAddr())) {
            throw new ApiException(HttpStatus.TOO_MANY_REQUESTS, "Too many scans. Please try again later.");
        }
        return scans.scan(photo);
    }
}
