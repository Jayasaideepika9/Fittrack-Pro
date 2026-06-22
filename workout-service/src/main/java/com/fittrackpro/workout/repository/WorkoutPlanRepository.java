package com.fittrackpro.workout.repository;

import com.fittrackpro.workout.entity.WorkoutPlan;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutPlanRepository extends JpaRepository<WorkoutPlan, Long> {

    List<WorkoutPlan> findByTrainerId(Long trainerId);

    List<WorkoutPlan> findByUserId(Long userId);

    List<WorkoutPlan> findByUserIdAndAssignedDate(Long userId, LocalDate assignedDate);
}
