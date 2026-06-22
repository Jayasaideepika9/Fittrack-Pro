package com.fittrackpro.diet.repository;

import com.fittrackpro.diet.entity.DietPlanCompletion;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DietPlanCompletionRepository extends JpaRepository<DietPlanCompletion, Long> {

    List<DietPlanCompletion> findByUserId(Long userId);

    List<DietPlanCompletion> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
}
