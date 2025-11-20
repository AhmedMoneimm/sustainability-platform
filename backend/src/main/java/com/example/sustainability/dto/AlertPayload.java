package com.example.sustainability.dto;

import com.example.sustainability.model.AlertSeverity;

public record AlertPayload(Long assetId, AlertSeverity severity, String message) {}

