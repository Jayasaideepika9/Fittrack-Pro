package com.fittrackpro.diet.repository;

import com.fittrackpro.diet.entity.DietPlan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DietPlanRepository extends JpaRepository<DietPlan, Long> {

    List<DietPlan> findByTrainerId(Long trainerId);

    List<DietPlan> findByUserId(Long userId);

    List<DietPlan> findByUserIdAndAssignedDate(Long userId, LocalDate assignedDate);
}
