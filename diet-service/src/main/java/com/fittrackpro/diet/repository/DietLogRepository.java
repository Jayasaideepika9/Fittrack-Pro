package com.fittrackpro.diet.repository;

import com.fittrackpro.diet.entity.DietLog;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DietLogRepository extends JpaRepository<DietLog, Long> {

    List<DietLog> findByUserIdAndDate(Long userId, LocalDate date);

    List<DietLog> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}
