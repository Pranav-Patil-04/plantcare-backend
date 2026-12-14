package com.plantcare.service;

/** Raw answer from the vision model (or the demo). */
public record ScanResult(String plant, String scientificName, String health, String fertilizer) {}
