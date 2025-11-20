package com.example.sustainability.controller;

import com.example.sustainability.dto.*;
import com.example.sustainability.service.MonitoringService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MonitoringController {

	private final MonitoringService monitoringService;

	public MonitoringController(MonitoringService monitoringService) {
		this.monitoringService = monitoringService;
	}

	@GetMapping("/assets")
	public List<AssetView> listAssets() {
		return monitoringService.fetchAssets();
	}

	@PostMapping("/assets")
	public ResponseEntity<AssetView> createAsset(@RequestBody AssetCreateRequest request) {
		AssetView asset = monitoringService.createAsset(request);
		return ResponseEntity.ok(asset);
	}

	@PutMapping("/assets/{id}")
	public ResponseEntity<AssetView> updateAsset(@PathVariable Long id, @RequestBody AssetUpdateRequest request) {
		AssetView asset = monitoringService.updateAsset(id, request);
		return ResponseEntity.ok(asset);
	}

	@DeleteMapping("/assets/{id}")
	public ResponseEntity<Void> deleteAsset(@PathVariable Long id) {
		monitoringService.deleteAsset(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/telemetry/recent")
	public List<TelemetryView> recentTelemetry() {
		return monitoringService.fetchRecentTelemetry();
	}

	@PostMapping("/telemetry")
	public ResponseEntity<TelemetryView> createTelemetry(@RequestBody TelemetryCreateRequest request) {
		TelemetryView telemetry = monitoringService.createTelemetry(request);
		return ResponseEntity.ok(telemetry);
	}

	@DeleteMapping("/telemetry/{id}")
	public ResponseEntity<Void> deleteTelemetry(@PathVariable Long id) {
		monitoringService.deleteTelemetry(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/alerts")
	public List<AlertView> activeAlerts() {
		return monitoringService.fetchActiveAlerts();
	}

	@PostMapping("/alerts")
	public AlertView raiseAlert(@RequestBody AlertPayload payload) {
		return monitoringService.raiseAlert(payload);
	}

	@PostMapping("/alerts/{id}/resolve")
	public ResponseEntity<Void> resolveAlert(@PathVariable Long id) {
		monitoringService.resolveAlert(id);
		return ResponseEntity.accepted().build();
	}

	@DeleteMapping("/alerts/{id}")
	public ResponseEntity<Void> deleteAlert(@PathVariable Long id) {
		monitoringService.deleteAlert(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/dashboard")
	public DashboardSummary dashboardSummary() {
		return monitoringService.buildSummary();
	}

	@GetMapping("/reports/export")
	public ResponseEntity<String> exportReport() {
		String report = monitoringService.exportReport();
		return ResponseEntity.ok()
				.header("Content-Disposition", "attachment; filename=report.csv")
				.header("Content-Type", "text/csv")
				.body(report);
	}
}

