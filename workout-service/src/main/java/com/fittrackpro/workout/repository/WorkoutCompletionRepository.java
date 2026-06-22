package com.fittrackpro.workout.repository;

import com.fittrackpro.workout.entity.WorkoutCompletion;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutCompletionRepository extends JpaRepository<WorkoutCompletion, Long> {

    List<WorkoutCompletion> findByUserId(Long userId);

    List<WorkoutCompletion> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    List<WorkoutCompletion> findByUserIdAndCompletedTrueAndDate(Long userId, LocalDate date);

    Optional<WorkoutCompletion> findFirstByUserIdAndWorkoutIdAndDateOrderByIdDesc(Long userId, Long workoutId, LocalDate date);

    long countByUserIdAndCompletedTrueAndDate(Long userId, LocalDate date);
}
