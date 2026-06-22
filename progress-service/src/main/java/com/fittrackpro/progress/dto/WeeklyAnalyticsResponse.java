package com.fittrackpro.progress.dto;

import java.time.LocalDate;
import java.util.List;

public class WeeklyAnalyticsResponse {

    private Long userId;
    private LocalDate startDate;
    private LocalDate endDate;
    private List<WeeklyProgressItem> progress;

    public WeeklyAnalyticsResponse() {
        // Required by framework serialization or persistence.
    }

    public WeeklyAnalyticsResponse(Long userId, LocalDate startDate, LocalDate endDate, List<WeeklyProgressItem> progress) {
        this.userId = userId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.progress = progress;
    }

    public Long getUserId() {
        return userId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public List<WeeklyProgressItem> getProgress() {
        return progress;
    }
}
