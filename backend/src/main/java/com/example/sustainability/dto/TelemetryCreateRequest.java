package com.example.sustainability.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record TelemetryCreateRequest(
	@NotNull Long assetId,
	@Positive double energyUsage,
	@Positive double carbonIntensity
) {}

