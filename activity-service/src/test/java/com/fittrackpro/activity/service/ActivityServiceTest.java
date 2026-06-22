package com.fittrackpro.activity.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import com.fittrackpro.activity.dto.ActivityRequest;
import com.fittrackpro.activity.dto.ActivityResponse;
import com.fittrackpro.activity.dto.DailyActivitySummaryResponse;
import com.fittrackpro.activity.entity.Activity;
import com.fittrackpro.activity.repository.ActivityRepository;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ActivityServiceTest {

    @Mock
    private ActivityRepository activityRepository;

    @InjectMocks
    private ActivityService activityService;

    @Test
    void saveActivityShouldPersistAndReturnResponse() {
        ActivityRequest request = new ActivityRequest();
        request.setUserId(2L);
        request.setStepGoal(10000);
        request.setStepGoalCompleted(false);
        request.setCaloriesBurned(300.0);
        request.setDate(LocalDate.of(2026, 4, 8));

        when(activityRepository.findFirstByUserIdAndDateOrderByIdDesc(2L, LocalDate.of(2026, 4, 8)))
                .thenReturn(java.util.Optional.empty());

        when(activityRepository.save(any(Activity.class))).thenAnswer(invocation -> {
            Activity activity = invocation.getArgument(0);
            activity.setId(7L);
            return activity;
        });

        ActivityResponse response = activityService.saveActivity(request);

        assertEquals(7L, response.getId());
        assertEquals(10000, response.getStepGoal());
        assertEquals(false, response.getStepGoalCompleted());
        assertEquals(300.0, response.getCaloriesBurned());
    }

    @Test
    void getDailySummaryShouldAggregateCalories() {
        Activity one = new Activity();
        one.setStepGoal(10000);
        one.setStepGoalCompleted(true);
        one.setCaloriesBurned(180.0);
        Activity two = new Activity();
        two.setCaloriesBurned(120.0);

        when(activityRepository.findByUserIdAndDate(2L, LocalDate.of(2026, 4, 8))).thenReturn(List.of(one, two));

        DailyActivitySummaryResponse response = activityService.getDailySummary(2L, LocalDate.of(2026, 4, 8));

        assertEquals(10000, response.getTotalStepGoal());
        assertEquals(true, response.getStepGoalCompleted());
        assertEquals(300.0, response.getTotalCaloriesBurned());
    }
}
