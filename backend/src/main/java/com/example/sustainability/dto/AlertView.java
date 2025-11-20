package com.example.sustainability.dto;

import com.example.sustainability.model.AlertSeverity;

import java.time.LocalDateTime;

public record AlertView(Long id, String assetName, AlertSeverity severity, String message, LocalDateTime createdAt,
                        boolean resolved) {}

