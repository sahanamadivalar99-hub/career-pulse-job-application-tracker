package com.tracker.dto;

import java.util.List;
import java.util.Map;

public class DashboardStatsDto {
    private long totalApplications;
    private long appliedCount;
    private long inReviewCount;
    private long shortlistedCount;
    private long interviewCount;
    private long offerCount;
    private long rejectedCount;
    private long activeApplicationsCount;
    private long interviewsAttendedCount;
    private long upcomingInterviewsCount;
    private int successRate;
    private long pendingRemindersCount;
    private int latestAtsScore;
    private int resumeScoreImprovement;

    // Monthly data for chart (Month name -> Count)
    private Map<String, Long> monthlyTrend;

    // Status breakdown for donut chart
    private Map<String, Long> statusBreakdown;

    // Resume score progression over time (Month/Version -> Score)
    private Map<String, Integer> scoreProgression;

    // Activity timeline items
    private List<ActivityTimelineItemDto> activityTimeline;

    public DashboardStatsDto() {}

    public long getTotalApplications() {
        return totalApplications;
    }

    public void setTotalApplications(long totalApplications) {
        this.totalApplications = totalApplications;
    }

    public long getAppliedCount() {
        return appliedCount;
    }

    public void setAppliedCount(long appliedCount) {
        this.appliedCount = appliedCount;
    }

    public long getInReviewCount() {
        return inReviewCount;
    }

    public void setInReviewCount(long inReviewCount) {
        this.inReviewCount = inReviewCount;
    }

    public long getInterviewCount() {
        return interviewCount;
    }

    public void setInterviewCount(long interviewCount) {
        this.interviewCount = interviewCount;
    }

    public long getOfferCount() {
        return offerCount;
    }

    public void setOfferCount(long offerCount) {
        this.offerCount = offerCount;
    }

    public long getRejectedCount() {
        return rejectedCount;
    }

    public void setRejectedCount(long rejectedCount) {
        this.rejectedCount = rejectedCount;
    }

    public long getPendingRemindersCount() {
        return pendingRemindersCount;
    }

    public void setPendingRemindersCount(long pendingRemindersCount) {
        this.pendingRemindersCount = pendingRemindersCount;
    }

    public int getLatestAtsScore() {
        return latestAtsScore;
    }

    public void setLatestAtsScore(int latestAtsScore) {
        this.latestAtsScore = latestAtsScore;
    }

    public Map<String, Long> getMonthlyTrend() {
        return monthlyTrend;
    }

    public void setMonthlyTrend(Map<String, Long> monthlyTrend) {
        this.monthlyTrend = monthlyTrend;
    }

    public Map<String, Long> getStatusBreakdown() {
        return statusBreakdown;
    }

    public void setStatusBreakdown(Map<String, Long> statusBreakdown) {
        this.statusBreakdown = statusBreakdown;
    }

    public long getShortlistedCount() {
        return shortlistedCount;
    }

    public void setShortlistedCount(long shortlistedCount) {
        this.shortlistedCount = shortlistedCount;
    }

    public long getActiveApplicationsCount() {
        return activeApplicationsCount;
    }

    public void setActiveApplicationsCount(long activeApplicationsCount) {
        this.activeApplicationsCount = activeApplicationsCount;
    }

    public long getInterviewsAttendedCount() {
        return interviewsAttendedCount;
    }

    public void setInterviewsAttendedCount(long interviewsAttendedCount) {
        this.interviewsAttendedCount = interviewsAttendedCount;
    }

    public long getUpcomingInterviewsCount() {
        return upcomingInterviewsCount;
    }

    public void setUpcomingInterviewsCount(long upcomingInterviewsCount) {
        this.upcomingInterviewsCount = upcomingInterviewsCount;
    }

    public int getSuccessRate() {
        return successRate;
    }

    public void setSuccessRate(int successRate) {
        this.successRate = successRate;
    }

    public int getResumeScoreImprovement() {
        return resumeScoreImprovement;
    }

    public void setResumeScoreImprovement(int resumeScoreImprovement) {
        this.resumeScoreImprovement = resumeScoreImprovement;
    }

    public Map<String, Integer> getScoreProgression() {
        return scoreProgression;
    }

    public void setScoreProgression(Map<String, Integer> scoreProgression) {
        this.scoreProgression = scoreProgression;
    }

    public List<ActivityTimelineItemDto> getActivityTimeline() {
        return activityTimeline;
    }

    public void setActivityTimeline(List<ActivityTimelineItemDto> activityTimeline) {
        this.activityTimeline = activityTimeline;
    }
}
