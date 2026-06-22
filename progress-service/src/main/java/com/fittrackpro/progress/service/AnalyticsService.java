package com.fittrackpro.progress.service;

import com.fittrackpro.progress.dto.DailyActivitySummaryResponse;
import com.fittrackpro.progress.dto.DailyAnalyticsResponse;
import com.fittrackpro.progress.dto.DailyCaloriesResponse;
import com.fittrackpro.progress.dto.WeeklyActivitySummaryResponse;
import com.fittrackpro.progress.dto.WeeklyAnalyticsResponse;
import com.fittrackpro.progress.dto.WeeklyCaloriesResponse;
import com.fittrackpro.progress.dto.WeeklyProgressItem;
import com.fittrackpro.progress.dto.WorkoutDailySummaryResponse;
import com.fittrackpro.progress.dto.UserProfileResponse;
import com.fittrackpro.progress.entity.AnalyticsSnapshot;
import com.fittrackpro.progress.repository.AnalyticsSnapshotRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class AnalyticsService {

    private final WebClient.Builder webClientBuilder;
    private final AnalyticsSnapshotRepository analyticsSnapshotRepository;

    public AnalyticsService(WebClient.Builder webClientBuilder, AnalyticsSnapshotRepository analyticsSnapshotRepository) {
        this.webClientBuilder = webClientBuilder;
        this.analyticsSnapshotRepository = analyticsSnapshotRepository;
    }

    public DailyAnalyticsResponse getDailyAnalytics(Long userId, LocalDate date, String authorizationHeader) {
        DailyCaloriesResponse calories = webClientBuilder.build().get()
                .uri("lb://DIET-SERVICE/diet/user/{userId}/totalCalories?date={date}", userId, date)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(DailyCaloriesResponse.class)
                .block();

        DailyActivitySummaryResponse activity = webClientBuilder.build().get()
                .uri("lb://ACTIVITY-SERVICE/activity/user/{userId}/daily?date={date}", userId, date)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(DailyActivitySummaryResponse.class)
                .block();

        WorkoutDailySummaryResponse workout = webClientBuilder.build().get()
                .uri("lb://WORKOUT-SERVICE/workouts/user/{userId}/daily?date={date}", userId, date)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(WorkoutDailySummaryResponse.class)
                .block();

        UserProfileResponse profile = webClientBuilder.build().get()
                .uri("lb://USER-SERVICE/users/{userId}", userId)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(UserProfileResponse.class)
                .block();

        saveSnapshot(userId, date, "DAILY");

        return new DailyAnalyticsResponse(
                userId,
                date,
                calories != null ? calories.getTotalCalories() : 0D,
                calories != null ? calories.getTotalProtein() : 0D,
                activity != null ? activity.getTotalStepGoal() : 0,
                activity != null && Boolean.TRUE.equals(activity.getStepGoalCompleted()),
                (activity != null ? activity.getTotalCaloriesBurned() : 0D)
                        + (workout != null ? workout.getTotalCaloriesBurned() : 0D),
                workout != null ? workout.getCompletedCount() : 0L,
                profile != null ? profile.getBmi() : null,
                profile != null ? profile.getBmiCategory() : "UNAVAILABLE"
        );
    }

    public WeeklyAnalyticsResponse getWeeklyAnalytics(Long userId, LocalDate startDate, String authorizationHeader) {
        LocalDate endDate = startDate.plusDays(6);

        List<WeeklyCaloriesResponse> weeklyCalories = webClientBuilder.build().get()
                .uri("lb://DIET-SERVICE/diet/user/{userId}/weekly?startDate={startDate}&endDate={endDate}", userId, startDate, endDate)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<WeeklyCaloriesResponse>>() {
                })
                .blockOptional()
                .orElseGet(ArrayList::new);

        List<WeeklyActivitySummaryResponse> weeklyActivity = webClientBuilder.build().get()
                .uri("lb://ACTIVITY-SERVICE/activity/user/{userId}/weekly?startDate={startDate}&endDate={endDate}", userId, startDate, endDate)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<WeeklyActivitySummaryResponse>>() {
                })
                .blockOptional()
                .orElseGet(ArrayList::new);

        List<WorkoutDailySummaryResponse> weeklyWorkouts = webClientBuilder.build().get()
                .uri("lb://WORKOUT-SERVICE/workouts/user/{userId}/weekly?startDate={startDate}&endDate={endDate}", userId, startDate, endDate)
                .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<WorkoutDailySummaryResponse>>() {
                })
                .blockOptional()
                .orElseGet(ArrayList::new);

        Map<LocalDate, WeeklyProgressItem> progressMap = new HashMap<>();
        for (int offset = 0; offset < 7; offset++) {
            LocalDate currentDate = startDate.plusDays(offset);
            progressMap.put(currentDate, new WeeklyProgressItem(currentDate, 0D, 0D, 0, false, 0D, 0L));
        }

        for (WeeklyCaloriesResponse item : weeklyCalories) {
            WeeklyProgressItem current = progressMap.get(item.getDate());
            progressMap.put(item.getDate(), new WeeklyProgressItem(
                    current.getDate(),
                    item.getTotalCalories(),
                    item.getTotalProtein(),
                    current.getStepGoal(),
                    current.getStepGoalCompleted(),
                    current.getCaloriesBurned(),
                    current.getWorkoutsCompleted()
            ));
        }
        for (WeeklyActivitySummaryResponse item : weeklyActivity) {
            WeeklyProgressItem current = progressMap.get(item.getDate());
            progressMap.put(item.getDate(), new WeeklyProgressItem(
                    current.getDate(),
                    current.getCaloriesConsumed(),
                    current.getProteinConsumed(),
                    item.getTotalStepGoal(),
                    Boolean.TRUE.equals(item.getStepGoalCompleted()),
                    item.getTotalCaloriesBurned(),
                    current.getWorkoutsCompleted()
            ));
        }
        for (WorkoutDailySummaryResponse item : weeklyWorkouts) {
            WeeklyProgressItem current = progressMap.get(item.getDate());
            progressMap.put(item.getDate(), new WeeklyProgressItem(
                    current.getDate(),
                    current.getCaloriesConsumed(),
                    current.getProteinConsumed(),
                    current.getStepGoal(),
                    current.getStepGoalCompleted(),
                    current.getCaloriesBurned() + (item.getTotalCaloriesBurned() != null ? item.getTotalCaloriesBurned() : 0D),
                    item.getCompletedCount()
            ));
        }

        saveSnapshot(userId, startDate, "WEEKLY");

        return new WeeklyAnalyticsResponse(
                userId,
                startDate,
                endDate,
                progressMap.values().stream()
                        .sorted(Comparator.comparing(WeeklyProgressItem::getDate))
                        .toList()
        );
    }

    private void saveSnapshot(Long userId, LocalDate requestedDate, String viewType) {
        AnalyticsSnapshot snapshot = new AnalyticsSnapshot();
        snapshot.setUserId(userId);
        snapshot.setRequestedDate(requestedDate);
        snapshot.setViewType(viewType);
        snapshot.setGeneratedAt(LocalDateTime.now());
        analyticsSnapshotRepository.save(snapshot);
    }
}
