package com.fittrackpro.activity.service;

import com.fittrackpro.activity.dto.ActivityRequest;
import com.fittrackpro.activity.dto.ActivityResponse;
import com.fittrackpro.activity.dto.DailyActivitySummaryResponse;
import com.fittrackpro.activity.dto.WeeklyActivitySummaryResponse;
import com.fittrackpro.activity.entity.Activity;
import com.fittrackpro.activity.repository.ActivityRepository;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

@Service
public class ActivityService {

    private final ActivityRepository activityRepository;

    public ActivityService(ActivityRepository activityRepository) {
        this.activityRepository = activityRepository;
    }

    public ActivityResponse saveActivity(ActivityRequest request) {
        LocalDate activityDate = request.getDate() != null ? request.getDate() : LocalDate.now();
        Activity activity = activityRepository.findFirstByUserIdAndDateOrderByIdDesc(request.getUserId(), activityDate)
                .orElseGet(Activity::new);
        activity.setUserId(request.getUserId());
        activity.setStepGoal(request.getStepGoal());
        activity.setStepGoalCompleted(Boolean.TRUE.equals(request.getStepGoalCompleted()));
        activity.setCaloriesBurned(calculateStepCalories(request));
        activity.setDate(activityDate);
        activity = activityRepository.save(activity);
        return mapToResponse(activity);
    }

    public List<ActivityResponse> getActivities(Long userId) {
        return activityRepository.findByUserId(userId).stream().map(this::mapToResponse).toList();
    }

    public DailyActivitySummaryResponse getDailySummary(Long userId, LocalDate date) {
        List<Activity> activities = activityRepository.findByUserIdAndDate(userId, date);
        double totalCaloriesBurned = activities.stream()
                .map(Activity::getCaloriesBurned)
                .filter(java.util.Objects::nonNull)
                .mapToDouble(Double::doubleValue)
                .sum();
        int totalStepGoal = activities.stream().map(Activity::getStepGoal).filter(java.util.Objects::nonNull).mapToInt(Integer::intValue).sum();
        boolean completed = activities.stream().anyMatch(activity -> Boolean.TRUE.equals(activity.getStepGoalCompleted()));
        return new DailyActivitySummaryResponse(userId, date, totalStepGoal, completed, totalCaloriesBurned);
    }

    public List<WeeklyActivitySummaryResponse> getWeeklySummary(Long userId, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, List<Activity>> grouped = activityRepository.findByUserIdAndDateBetween(userId, startDate, endDate).stream()
                .collect(Collectors.groupingBy(Activity::getDate));
        return grouped.entrySet().stream()
                .map(entry -> new WeeklyActivitySummaryResponse(
                        entry.getKey(),
                        entry.getValue().stream().map(Activity::getStepGoal).filter(java.util.Objects::nonNull).mapToInt(Integer::intValue).sum(),
                        entry.getValue().stream().anyMatch(activity -> Boolean.TRUE.equals(activity.getStepGoalCompleted())),
                        entry.getValue().stream()
                                .map(Activity::getCaloriesBurned)
                                .filter(java.util.Objects::nonNull)
                                .mapToDouble(Double::doubleValue)
                                .sum()
                ))
                .sorted(Comparator.comparing(WeeklyActivitySummaryResponse::getDate))
                .toList();
    }

    private ActivityResponse mapToResponse(Activity activity) {
        return new ActivityResponse(
                activity.getId(),
                activity.getUserId(),
                activity.getStepGoal(),
                Boolean.TRUE.equals(activity.getStepGoalCompleted()),
                activity.getCaloriesBurned(),
                activity.getDate()
        );
    }

    private double calculateStepCalories(ActivityRequest request) {
        if (Boolean.TRUE.equals(request.getStepGoalCompleted())) {
            return Math.round((request.getStepGoal() != null ? request.getStepGoal() : 0) * 0.04 * 10D) / 10D;
        }
        return request.getCaloriesBurned() != null ? request.getCaloriesBurned() : 0D;
    }
}
