package com.example.sustainability.config;

import com.example.sustainability.model.AlertRecord;
import com.example.sustainability.model.AlertSeverity;
import com.example.sustainability.model.Asset;
import com.example.sustainability.model.AssetStatus;
import com.example.sustainability.model.TelemetryRecord;
import com.example.sustainability.repository.AlertRecordRepository;
import com.example.sustainability.repository.AssetRepository;
import com.example.sustainability.repository.TelemetryRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

	private final AssetRepository assetRepository;
	private final TelemetryRecordRepository telemetryRepository;
	private final AlertRecordRepository alertRepository;

	public DataInitializer(AssetRepository assetRepository, TelemetryRecordRepository telemetryRepository,
	                       AlertRecordRepository alertRepository) {
		this.assetRepository = assetRepository;
		this.telemetryRepository = telemetryRepository;
		this.alertRepository = alertRepository;
	}

	@Override
	@Transactional
	public void run(String... args) {
		if (assetRepository.count() > 0) {
			return;
		}

		Asset northDataCenter = assetRepository.save(Asset.builder()
				.name("Northern Solar Hub")
				.region("Scandinavia")
				.status(AssetStatus.OPTIMAL)
				.energyTarget(7200)
				.build());

		Asset portFacility = assetRepository.save(Asset.builder()
				.name("Baltic Port Logistics")
				.region("Northern Europe")
				.status(AssetStatus.WATCH)
				.energyTarget(5400)
				.build());

		Asset manufacturing = assetRepository.save(Asset.builder()
				.name("Urban Manufacturing Campus")
				.region("Central Europe")
				.status(AssetStatus.CRITICAL)
				.energyTarget(9000)
				.build());

		List<Asset> assets = List.of(northDataCenter, portFacility, manufacturing);

		LocalDateTime now = LocalDateTime.now();
		for (Asset asset : assets) {
			for (int hourBack = 1; hourBack <= 6; hourBack++) {
				telemetryRepository.save(TelemetryRecord.builder()
						.asset(asset)
						.capturedAt(now.minusHours(hourBack))
						.energyUsage(asset.getEnergyTarget() * 0.8 + hourBack * 12)
						.carbonIntensity(0.35 + hourBack * 0.01)
						.build());
			}
		}

		alertRepository.save(AlertRecord.builder()
				.asset(manufacturing)
				.message("Energy usage spike detected (line 2 batch run).")
				.severity(AlertSeverity.CRITICAL)
				.createdAt(now.minusMinutes(42))
				.resolved(false)
				.build());

		alertRepository.save(AlertRecord.builder()
				.asset(portFacility)
				.message("Weather sensor cutout, switching fallback HVAC mode.")
				.severity(AlertSeverity.WARNING)
				.createdAt(now.minusMinutes(120))
				.resolved(false)
				.build());

		alertRepository.save(AlertRecord.builder()
				.asset(northDataCenter)
				.message("Battery storage performance steady.")
				.severity(AlertSeverity.INFO)
				.createdAt(now.minusMinutes(200))
				.resolved(true)
				.build());
	}
}

