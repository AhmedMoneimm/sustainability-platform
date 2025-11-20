package com.example.sustainability.service;

import com.example.sustainability.dto.*;
import com.example.sustainability.model.AlertRecord;
import com.example.sustainability.model.Asset;
import com.example.sustainability.model.AlertSeverity;
import com.example.sustainability.model.AssetStatus;
import com.example.sustainability.model.TelemetryRecord;
import com.example.sustainability.repository.AlertRecordRepository;
import com.example.sustainability.repository.AssetRepository;
import com.example.sustainability.repository.TelemetryRecordRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

@Service
public class MonitoringService {

	private final AssetRepository assetRepository;
	private final TelemetryRecordRepository telemetryRepository;
	private final AlertRecordRepository alertRepository;
	private final EventPublisher eventPublisher;

	public MonitoringService(AssetRepository assetRepository, TelemetryRecordRepository telemetryRepository,
	                         AlertRecordRepository alertRepository, EventPublisher eventPublisher) {
		this.assetRepository = assetRepository;
		this.telemetryRepository = telemetryRepository;
		this.alertRepository = alertRepository;
		this.eventPublisher = eventPublisher;
	}

	@Transactional
	public List<AssetView> fetchAssets() {
		return assetRepository.findAll().stream()
				.map(asset -> new AssetView(asset.getId(), asset.getName(), asset.getRegion(), asset.getStatus(),
						asset.getEnergyTarget()))
				.toList();
	}

	@Transactional
	public List<TelemetryView> fetchRecentTelemetry() {
		return telemetryRepository.findTop15ByOrderByCapturedAtDesc().stream()
				.map(record -> new TelemetryView(record.getId(), record.getAsset().getId(), record.getAsset().getName(),
						record.getCapturedAt(), record.getEnergyUsage(), record.getCarbonIntensity()))
				.toList();
	}

	@Transactional
	public List<AlertView> fetchActiveAlerts() {
		return alertRepository.findByResolvedFalseOrderByCreatedAtAsc().stream()
				.map(record -> new AlertView(record.getId(), record.getAsset().getName(), record.getSeverity(),
						record.getMessage(), record.getCreatedAt(), record.isResolved()))
				.toList();
	}

	@Transactional
	public DashboardSummary buildSummary() {
		List<Asset> assets = assetRepository.findAll();
		List<TelemetryRecord> latest = telemetryRepository.findTop15ByOrderByCapturedAtDesc();
		long alertCount = alertRepository.findByResolvedFalseOrderByCreatedAtAsc().size();

		double avgEnergyUsage = latest.stream().mapToDouble(TelemetryRecord::getEnergyUsage).average().orElse(0);
		double avgCarbonIntensity = latest.stream().mapToDouble(TelemetryRecord::getCarbonIntensity).average().orElse(0);
		double totalTarget = assets.stream().mapToDouble(Asset::getEnergyTarget).sum();
		double averageTarget = assets.isEmpty() ? 0 : totalTarget / assets.size();
		double energyGap = averageTarget - avgEnergyUsage;

		List<TelemetryRecord> trendRecords = telemetryRepository.findSince(LocalDateTime.now().minusHours(12));
		Collections.reverse(trendRecords);
		List<KpiPoint> trend = trendRecords.stream()
				.limit(6)
				.map(record -> new KpiPoint(record.getCapturedAt()
						.format(DateTimeFormatter.ofPattern("HH:mm")), record.getEnergyUsage()))
				.toList();

		DashboardSummary summary = new DashboardSummary(assets.size(), alertCount, avgEnergyUsage, avgCarbonIntensity, energyGap, trend);
		eventPublisher.publish("telemetry-updates", summary);
		return summary;
	}

	@Transactional
	public AlertView raiseAlert(AlertPayload payload) {
		Asset asset = assetRepository.findById(payload.assetId())
				.orElseThrow(() -> new IllegalArgumentException("Asset missing"));
		AlertRecord alert = AlertRecord.builder()
				.asset(asset)
				.message(payload.message())
				.severity(payload.severity() == null ? AlertSeverity.INFO : payload.severity())
				.createdAt(LocalDateTime.now())
				.resolved(false)
				.build();
		alert = alertRepository.save(alert);
		AlertView view = new AlertView(alert.getId(), asset.getName(), alert.getSeverity(), alert.getMessage(),
				alert.getCreatedAt(), alert.isResolved());
		eventPublisher.publish("alerts-stream", view);
		return view;
	}

	@Transactional
	public void resolveAlert(Long id) {
		alertRepository.findById(id).ifPresent(alert -> {
			alert.setResolved(true);
			alertRepository.save(alert);
		});
	}

	@Transactional
	public void deleteAlert(Long id) {
		alertRepository.deleteById(id);
	}

	@Transactional
	public TelemetryView createTelemetry(TelemetryCreateRequest request) {
		Asset asset = assetRepository.findById(request.assetId())
				.orElseThrow(() -> new IllegalArgumentException("Asset not found"));

		TelemetryRecord record = TelemetryRecord.builder()
				.asset(asset)
				.energyUsage(request.energyUsage())
				.carbonIntensity(request.carbonIntensity())
				.capturedAt(LocalDateTime.now())
				.build();
		
		record = telemetryRepository.save(record);
		return new TelemetryView(record.getId(), asset.getId(), asset.getName(), record.getCapturedAt(), 
				record.getEnergyUsage(), record.getCarbonIntensity());
	}

	@Transactional
	public void deleteTelemetry(Long id) {
		telemetryRepository.deleteById(id);
	}

	@Transactional
	public AssetView createAsset(AssetCreateRequest request) {
		AssetStatus status = AssetStatus.OPTIMAL;
		if (request.status() != null) {
			try {
				status = AssetStatus.valueOf(request.status().toUpperCase());
			} catch (IllegalArgumentException e) {
				// Keep default
			}
		}

		Asset asset = Asset.builder()
				.name(request.name())
				.region(request.region())
				.energyTarget(request.energyTarget())
				.status(status)
				.build();
		asset = assetRepository.save(asset);
		return new AssetView(asset.getId(), asset.getName(), asset.getRegion(), asset.getStatus(), asset.getEnergyTarget());
	}

	@Transactional
	public AssetView updateAsset(Long id, AssetUpdateRequest request) {
		Asset asset = assetRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Asset not found"));

		if (request.name() != null) asset.setName(request.name());
		if (request.region() != null) asset.setRegion(request.region());
		if (request.energyTarget() != null) asset.setEnergyTarget(request.energyTarget());
		if (request.status() != null) {
			try {
				asset.setStatus(AssetStatus.valueOf(request.status().toUpperCase()));
			} catch (IllegalArgumentException e) {
				// Ignore invalid status
			}
		}

		asset = assetRepository.save(asset);
		return new AssetView(asset.getId(), asset.getName(), asset.getRegion(), asset.getStatus(), asset.getEnergyTarget());
	}

	@Transactional
	public void deleteAsset(Long id) {
		assetRepository.deleteById(id);
	}

	@Transactional
	public String exportReport() {
		List<Asset> assets = assetRepository.findAll();
		List<TelemetryRecord> telemetry = telemetryRepository.findTop15ByOrderByCapturedAtDesc();
		List<AlertRecord> alerts = alertRepository.findByResolvedFalseOrderByCreatedAtAsc();

		StringBuilder csv = new StringBuilder();
		csv.append("Report Type,ID,Name,Value,Timestamp\n");

		for (Asset asset : assets) {
			csv.append(String.format("Asset,%d,%s,Target: %.2f kWh,\n", 
				asset.getId(), asset.getName(), asset.getEnergyTarget()));
		}

		for (TelemetryRecord record : telemetry) {
			csv.append(String.format("Telemetry,%d,%s,Energy: %.2f kWh | Carbon: %.2f kgCO2,%s\n",
				record.getId(), record.getAsset().getName(), record.getEnergyUsage(), 
				record.getCarbonIntensity(), record.getCapturedAt()));
		}

		for (AlertRecord alert : alerts) {
			csv.append(String.format("Alert,%d,%s,%s - %s,%s\n",
				alert.getId(), alert.getAsset().getName(), alert.getSeverity(), 
				alert.getMessage(), alert.getCreatedAt()));
		}

		return csv.toString();
	}

}

