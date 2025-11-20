package com.example.sustainability.dto;

import java.util.List;

public record DashboardSummary(
	long assetCount,
	long activeAlerts,
	double avgEnergyUsage,
	double avgCarbonIntensity,
	double energyGap,
	List<KpiPoint> trend
) {}

