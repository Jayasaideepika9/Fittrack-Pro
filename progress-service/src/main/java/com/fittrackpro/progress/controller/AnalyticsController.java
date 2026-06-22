package com.fittrackpro.progress.controller;

import com.fittrackpro.progress.dto.DailyAnalyticsResponse;
import com.fittrackpro.progress.dto.WeeklyAnalyticsResponse;
import com.fittrackpro.progress.service.AnalyticsService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    public AnalyticsController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/user/{userId}/daily")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public DailyAnalyticsResponse getDailyAnalytics(@PathVariable Long userId,
                                                    @RequestParam(required = false)
                                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
                                                    @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return analyticsService.getDailyAnalytics(userId, date != null ? date : LocalDate.now(), authorizationHeader);
    }

    @GetMapping("/user/{userId}/weekly")
    @PreAuthorize("hasAnyRole('USER', 'TRAINER')")
    public WeeklyAnalyticsResponse getWeeklyAnalytics(@PathVariable Long userId,
                                                      @RequestParam(required = false)
                                                      @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                      @RequestHeader(HttpHeaders.AUTHORIZATION) String authorizationHeader) {
        return analyticsService.getWeeklyAnalytics(userId, startDate != null ? startDate : LocalDate.now().minusDays(6), authorizationHeader);
    }
}
