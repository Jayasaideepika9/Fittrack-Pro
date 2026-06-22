package com.fittrackpro.progress.repository;

import com.fittrackpro.progress.entity.AnalyticsSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalyticsSnapshotRepository extends JpaRepository<AnalyticsSnapshot, Long> {
}
