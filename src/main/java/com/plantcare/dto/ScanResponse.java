package com.plantcare.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * "plant", "health" and "fertilizer" are the keys the existing scan.js already reads.
 * "demo" is true when no AI key is configured and a sample result is returned.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ScanResponse(String plant, String scientificName, String health, String fertilizer,
                           ProductResponse product, boolean demo) {}
