package com.example.sustainability.dto;

import java.time.LocalDateTime;

public record TelemetryView(Long id, Long assetId, String assetName, LocalDateTime capturedAt, double energyUsage,
                            double carbonIntensity) {}

