package com.example.sustainability.repository;

import com.example.sustainability.model.AlertRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AlertRecordRepository extends JpaRepository<AlertRecord, Long> {

	List<AlertRecord> findByResolvedFalseOrderByCreatedAtAsc();
}

