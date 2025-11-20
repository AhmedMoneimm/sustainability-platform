package com.example.sustainability.dto;

public record AssetUpdateRequest(
	String name,
	String region,
	Double energyTarget,
	String status
) {}

