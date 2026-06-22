package com.fittrackpro.workout.repository;

import com.fittrackpro.workout.entity.WorkoutCatalogItem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WorkoutCatalogItemRepository extends JpaRepository<WorkoutCatalogItem, Long> {

    boolean existsByWorkoutNameIgnoreCase(String workoutName);

    Optional<WorkoutCatalogItem> findByWorkoutNameIgnoreCase(String workoutName);

    List<WorkoutCatalogItem> findAllByOrderByCategoryAscWorkoutNameAsc();
}
