package com.fittrackpro.activity.controller;

import com.fittrackpro.activity.dto.ActivityRequest;
import com.fittrackpro.activity.dto.ActivityResponse;
import com.fittrackpro.activity.dto.DailyActivitySummaryResponse;
import com.fittrackpro.activity.dto.WeeklyActivitySummaryResponse;
import com.fittrackpro.activity.service.ActivityService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    private final ActivityService activityService;

    public ActivityController(ActivityService activityService) {
        this.activityService = activityService;
    }

    @PostMapping("/entries")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    @ResponseStatus(HttpStatus.CREATED)
    public ActivityResponse saveActivity(@Valid @RequestBody ActivityRequest request) {
        return activityService.saveActivity(request);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<ActivityResponse> getActivities(@PathVariable Long userId) {
        return activityService.getActivities(userId);
    }

    @GetMapping("/user/{userId}/daily")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public DailyActivitySummaryResponse getDailySummary(@PathVariable Long userId,
                                                        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return activityService.getDailySummary(userId, date);
    }

    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public List<WeeklyActivitySummaryResponse> getWeeklySummary(@PathVariable Long userId,
                                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                                @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return activityService.getWeeklySummary(userId, startDate, endDate);
    }
}
