package com.example.sustainability.repository;

import com.example.sustainability.model.TelemetryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface TelemetryRecordRepository extends JpaRepository<TelemetryRecord, Long> {

	List<TelemetryRecord> findTop15ByOrderByCapturedAtDesc();

	@Query("SELECT t FROM TelemetryRecord t WHERE t.capturedAt >= :since ORDER BY t.capturedAt DESC")
	List<TelemetryRecord> findSince(@Param("since") LocalDateTime since);
}

