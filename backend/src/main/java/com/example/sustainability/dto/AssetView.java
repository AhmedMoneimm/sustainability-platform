package com.example.sustainability.dto;

import com.example.sustainability.model.AssetStatus;

public record AssetView(Long id, String name, String region, AssetStatus status, double energyTarget) {}

