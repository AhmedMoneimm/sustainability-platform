package com.example.sustainability.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record AssetCreateRequest(
	@NotBlank String name,
	@NotBlank String region,
	@Positive double energyTarget,
	String status
) {}

