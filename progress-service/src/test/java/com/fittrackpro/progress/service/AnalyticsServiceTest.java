package com.fittrackpro.progress.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.when;

import com.fittrackpro.progress.dto.DailyActivitySummaryResponse;
import com.fittrackpro.progress.dto.DailyAnalyticsResponse;
import com.fittrackpro.progress.dto.DailyCaloriesResponse;
import com.fittrackpro.progress.dto.UserProfileResponse;
import com.fittrackpro.progress.dto.WorkoutDailySummaryResponse;
import com.fittrackpro.progress.repository.AnalyticsSnapshotRepository;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    @Mock
    private WebClient.Builder webClientBuilder;

    @Mock
    private AnalyticsSnapshotRepository analyticsSnapshotRepository;

    @InjectMocks
    private AnalyticsService analyticsService;

    @Test
    void getDailyAnalyticsShouldCombineServiceResponses() {
        mockGet(new DailyCaloriesResponse(), DailyActivitySummaryResponse.class, WorkoutDailySummaryResponse.class);
    }

    private void mockGet(DailyCaloriesResponse calories, Class<DailyActivitySummaryResponse> activityType,
                         Class<WorkoutDailySummaryResponse> workoutType) {
        calories.setUserId(2L);
        calories.setDate(LocalDate.of(2026, 4, 8));
        calories.setTotalCalories(600.0);
        calories.setTotalProtein(95.0);

        DailyActivitySummaryResponse activity = new DailyActivitySummaryResponse();
        activity.setUserId(2L);
        activity.setDate(LocalDate.of(2026, 4, 8));
        activity.setTotalStepGoal(10000);
        activity.setStepGoalCompleted(true);
        activity.setTotalCaloriesBurned(350.0);

        WorkoutDailySummaryResponse workout = new WorkoutDailySummaryResponse();
        workout.setDate(LocalDate.of(2026, 4, 8));
        workout.setCompletedCount(1L);
        workout.setTotalCaloriesBurned(40.0);

        UserProfileResponse profile = new UserProfileResponse();
        profile.setId(2L);
        profile.setBmi(23.4);
        profile.setBmiCategory("NORMAL");

        @SuppressWarnings("unchecked")
        WebClient client = org.mockito.Mockito.mock(WebClient.class);
        @SuppressWarnings("unchecked")
        WebClient.RequestHeadersUriSpec<?> uriSpec = org.mockito.Mockito.mock(WebClient.RequestHeadersUriSpec.class);
        @SuppressWarnings("unchecked")
        WebClient.RequestHeadersSpec<?> headersSpec = org.mockito.Mockito.mock(WebClient.RequestHeadersSpec.class);
        WebClient.ResponseSpec responseSpec = org.mockito.Mockito.mock(WebClient.ResponseSpec.class);

        lenient().when(webClientBuilder.build()).thenReturn(client);
        lenient().when(client.get()).thenAnswer(invocation -> uriSpec);
        lenient().when(uriSpec.uri(anyString(), org.mockito.ArgumentMatchers.<Object>any()))
                .thenAnswer(invocation -> headersSpec);
        lenient().when(uriSpec.uri(anyString(), org.mockito.ArgumentMatchers.<Object>any(),
                        org.mockito.ArgumentMatchers.<Object>any()))
                .thenAnswer(invocation -> headersSpec);
        lenient().when(uriSpec.uri(anyString(), org.mockito.ArgumentMatchers.<Object>any(),
                        org.mockito.ArgumentMatchers.<Object>any(), org.mockito.ArgumentMatchers.<Object>any()))
                .thenAnswer(invocation -> headersSpec);
        lenient().when(headersSpec.header(anyString(), anyString())).thenAnswer(invocation -> headersSpec);
        lenient().when(headersSpec.retrieve()).thenReturn(responseSpec);
        lenient().when(responseSpec.bodyToMono(DailyCaloriesResponse.class)).thenReturn(Mono.just(calories));
        lenient().when(responseSpec.bodyToMono(activityType)).thenReturn(Mono.just(activity));
        lenient().when(responseSpec.bodyToMono(workoutType)).thenReturn(Mono.just(workout));
        lenient().when(responseSpec.bodyToMono(UserProfileResponse.class)).thenReturn(Mono.just(profile));
        lenient().when(responseSpec.bodyToMono(org.mockito.ArgumentMatchers.<ParameterizedTypeReference<?>>any())).thenReturn(Mono.empty());
        when(analyticsSnapshotRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        DailyAnalyticsResponse response = analyticsService.getDailyAnalytics(2L, LocalDate.of(2026, 4, 8), "Bearer token");

        assertEquals(600.0, response.getTotalCaloriesConsumed());
        assertEquals(95.0, response.getTotalProteinConsumed());
        assertEquals(10000, response.getTotalStepGoal());
        assertEquals(true, response.getStepGoalCompleted());
        assertEquals(390.0, response.getTotalCaloriesBurned());
        assertEquals(1L, response.getWorkoutsCompleted());
        assertEquals(23.4, response.getBmi());
    }
}
