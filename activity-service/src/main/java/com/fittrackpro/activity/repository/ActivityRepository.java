package com.fittrackpro.activity.repository;

import com.fittrackpro.activity.entity.Activity;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ActivityRepository extends JpaRepository<Activity, Long> {

    List<Activity> findByUserId(Long userId);

    List<Activity> findByUserIdAndDate(Long userId, LocalDate date);

    List<Activity> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);

    java.util.Optional<Activity> findFirstByUserIdAndDateOrderByIdDesc(Long userId, LocalDate date);
}
