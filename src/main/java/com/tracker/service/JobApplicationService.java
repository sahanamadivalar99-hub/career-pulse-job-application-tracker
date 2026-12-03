package com.tracker.service;

import com.tracker.dto.ActivityTimelineItemDto;
import com.tracker.dto.DashboardStatsDto;
import com.tracker.model.ApplicationStatus;
import com.tracker.model.JobApplication;
import com.tracker.model.Reminder;
import com.tracker.model.ReminderType;
import com.tracker.model.ResumeAnalysis;
import com.tracker.model.User;
import com.tracker.repository.JobApplicationRepository;
import com.tracker.repository.ReminderRepository;
import com.tracker.repository.ResumeAnalysisRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class JobApplicationService {

    @Autowired
    private JobApplicationRepository applicationRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Autowired
    private ResumeAnalysisRepository resumeAnalysisRepository;

    @Autowired
    private CompanyService companyService;

    @Autowired
    private UserService userService;

    @Autowired
    private DemoDataService demoDataService;

    public List<JobApplication> getAllApplications() {
        return getAllApplications(userService.getCurrentUser());
    }

    public List<JobApplication> getAllApplications(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        if (user.isDemoUser() && applicationRepository.countByUser(user) == 0) {
            demoDataService.seedOrUpdateDemoData();
        }
        return applicationRepository.findAllByUserOrderByApplicationDateDesc(user);
    }

    public List<JobApplication> searchApplications(String keyword, ApplicationStatus status) {
        return searchApplications(keyword, status, userService.getCurrentUser());
    }

    public List<JobApplication> searchApplications(String keyword, ApplicationStatus status, User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        return applicationRepository.searchApplicationsByUser(user, keyword, status);
    }

    public Optional<JobApplication> getApplicationById(Long id) {
        return getApplicationById(id, userService.getCurrentUser());
    }

    public Optional<JobApplication> getApplicationById(Long id, User user) {
        if (id == null || user == null) {
            return Optional.empty();
        }
        return applicationRepository.findByIdAndUser(id, user);
    }

    @Transactional
    public JobApplication saveApplication(JobApplication application) {
        return saveApplication(application, userService.getCurrentUser());
    }

    @Transactional
    public JobApplication saveApplication(JobApplication application, User user) {
        if (user == null) {
            throw new IllegalArgumentException("You must be signed in to save a job application.");
        }
        JobApplication target;
        if (application.getId() != null) {
            target = applicationRepository.findByIdAndUser(application.getId(), user)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found or unauthorized for id: " + application.getId()));
            target.setCompanyName(application.getCompanyName());
            target.setJobRole(application.getJobRole());
            target.setStatus(application.getStatus() != null ? application.getStatus() : ApplicationStatus.APPLIED);
            target.setApplicationDate(application.getApplicationDate() != null ? application.getApplicationDate() : LocalDate.now());
            target.setLocation(application.getLocation());
            target.setSalaryRange(application.getSalaryRange());
            target.setJobLink(application.getJobLink());
            target.setInterviewDate(application.getInterviewDate());
            target.setNextFollowUpDate(application.getNextFollowUpDate());
            target.setJobDescription(application.getJobDescription());
            target.setNotes(application.getNotes());
        } else {
            target = application;
            target.setUser(user);
            if (target.getStatus() == null) {
                target.setStatus(ApplicationStatus.APPLIED);
            }
            if (target.getApplicationDate() == null) {
                target.setApplicationDate(LocalDate.now());
            }
        }
        JobApplication saved = applicationRepository.save(target);

        // Auto-register company for this user if it doesn't already exist
        if (saved.getCompanyName() != null && !saved.getCompanyName().isBlank()) {
            companyService.getOrCreateCompany(saved.getCompanyName(), saved.getLocation(), user);
        }

        return saved;
    }

    @Transactional
    public JobApplication updateStatus(Long id, ApplicationStatus newStatus) {
        return updateStatus(id, newStatus, userService.getCurrentUser());
    }

    @Transactional
    public JobApplication updateStatus(Long id, ApplicationStatus newStatus, User user) {
        if (user == null) {
            throw new IllegalArgumentException("You must be signed in to update application status.");
        }
        JobApplication application = applicationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Application not found or unauthorized for id: " + id));
        application.setStatus(newStatus);
        return applicationRepository.save(application);
    }

    @Transactional
    public void deleteApplication(Long id) {
        deleteApplication(id, userService.getCurrentUser());
    }

    @Transactional
    public void deleteApplication(Long id, User user) {
        if (user == null) {
            throw new IllegalArgumentException("You must be signed in to delete an application.");
        }
        JobApplication app = applicationRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Application not found or unauthorized for id: " + id));
        // Unlink any reminders referencing this application to prevent foreign key constraint errors
        List<Reminder> linkedReminders = reminderRepository.findByApplication(app);
        for (Reminder r : linkedReminders) {
            r.setApplication(null);
            reminderRepository.save(r);
        }
        applicationRepository.delete(app);
    }

    public Map<ApplicationStatus, List<JobApplication>> getApplicationsGroupedByStatus() {
        return getApplicationsGroupedByStatus(userService.getCurrentUser());
    }

    public Map<ApplicationStatus, List<JobApplication>> getApplicationsGroupedByStatus(User user) {
        Map<ApplicationStatus, List<JobApplication>> grouped = new LinkedHashMap<>();
        for (ApplicationStatus status : ApplicationStatus.values()) {
            grouped.put(status, new ArrayList<>());
        }
        if (user == null) {
            return grouped;
        }

        List<JobApplication> all = applicationRepository.findAllByUserOrderByApplicationDateDesc(user);
        for (JobApplication app : all) {
            grouped.computeIfAbsent(app.getStatus() != null ? app.getStatus() : ApplicationStatus.APPLIED, k -> new ArrayList<>()).add(app);
        }
        return grouped;
    }

    public List<JobApplication> getRecentApplications() {
        return getRecentApplications(userService.getCurrentUser());
    }

    public List<JobApplication> getRecentApplications(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        return applicationRepository.findTop5ByUserOrderByCreatedAtDesc(user);
    }

    public List<JobApplication> getUpcomingInterviews() {
        return getUpcomingInterviews(userService.getCurrentUser());
    }

    public List<JobApplication> getUpcomingInterviews(User user) {
        if (user == null) {
            return Collections.emptyList();
        }
        return applicationRepository.findUpcomingInterviewsByUser(user);
    }

    public DashboardStatsDto getDashboardStatistics() {
        return getDashboardStatistics(userService.getCurrentUser());
    }

    public DashboardStatsDto getDashboardStatistics(User user) {
        DashboardStatsDto stats = new DashboardStatsDto();
        if (user == null) {
            stats.setStatusBreakdown(new LinkedHashMap<>());
            stats.setMonthlyTrend(new LinkedHashMap<>());
            stats.setScoreProgression(new LinkedHashMap<>());
            stats.setActivityTimeline(Collections.emptyList());
            return stats;
        }
        if (user.isDemoUser() && applicationRepository.countByUser(user) == 0) {
            demoDataService.seedOrUpdateDemoData();
        }

        long total = applicationRepository.countByUser(user);
        long applied = applicationRepository.countByUserAndStatus(user, ApplicationStatus.APPLIED);
        long inReview = applicationRepository.countByUserAndStatus(user, ApplicationStatus.IN_REVIEW);
        long shortlisted = applicationRepository.countByUserAndStatus(user, ApplicationStatus.SHORTLISTED);
        long interview = applicationRepository.countByUserAndStatus(user, ApplicationStatus.INTERVIEW);
        long offer = applicationRepository.countByUserAndStatus(user, ApplicationStatus.OFFER);
        long rejected = applicationRepository.countByUserAndStatus(user, ApplicationStatus.REJECTED);
        long reminders = reminderRepository.countByUserAndCompletedFalse(user);

        long attendedInterviews = reminderRepository.countByUserAndTypeAndCompletedTrue(user, ReminderType.INTERVIEW);
        long upcomingInterviews = reminderRepository.countByUserAndTypeAndCompletedFalse(user, ReminderType.INTERVIEW);
        long activeApplications = applied + inReview + shortlisted + interview;
        int successRate = total > 0 ? (int) Math.round(((double) (interview + offer + shortlisted) / total) * 100) : 0;

        stats.setTotalApplications(total);
        stats.setAppliedCount(applied);
        stats.setInReviewCount(inReview);
        stats.setShortlistedCount(shortlisted);
        stats.setInterviewCount(interview);
        stats.setOfferCount(offer);
        stats.setRejectedCount(rejected);
        stats.setActiveApplicationsCount(activeApplications);
        stats.setInterviewsAttendedCount(attendedInterviews);
        stats.setUpcomingInterviewsCount(upcomingInterviews);
        stats.setSuccessRate(successRate);
        stats.setPendingRemindersCount(reminders);

        // Historical ATS analyses & progression
        List<ResumeAnalysis> historicalAnalyses = resumeAnalysisRepository.findAllByResumeUserOrderByAnalyzedAtAsc(user);
        Map<String, Integer> scoreMap = new LinkedHashMap<>();
        DateTimeFormatter scoreMonthFmt = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
        for (ResumeAnalysis ra : historicalAnalyses) {
            if (ra.getAnalyzedAt() != null) {
                String label = ra.getAnalyzedAt().format(scoreMonthFmt);
                scoreMap.put(label, ra.getAtsScore());
            }
        }
        stats.setScoreProgression(scoreMap);

        if (!historicalAnalyses.isEmpty()) {
            int firstScore = historicalAnalyses.get(0).getAtsScore();
            int lastScore = historicalAnalyses.get(historicalAnalyses.size() - 1).getAtsScore();
            stats.setLatestAtsScore(lastScore);
            stats.setResumeScoreImprovement(lastScore - firstScore);
        } else {
            stats.setLatestAtsScore(0);
            stats.setResumeScoreImprovement(0);
        }

        // Status breakdown for Doughnut Chart
        Map<String, Long> breakdown = new LinkedHashMap<>();
        breakdown.put("Applied", applied);
        breakdown.put("In Review", inReview);
        breakdown.put("Shortlisted", shortlisted);
        breakdown.put("Interviews", interview);
        breakdown.put("Offers", offer);
        breakdown.put("Rejected", rejected);
        stats.setStatusBreakdown(breakdown);

        // Monthly trends (Last 6 months) for this user
        Map<String, Long> monthly = new LinkedHashMap<>();
        LocalDate now = LocalDate.now();
        DateTimeFormatter monthKeyFormatter = DateTimeFormatter.ofPattern("yyyy-MM");
        DateTimeFormatter monthDisplayFormatter = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

        Map<String, String> keyToDisplay = new LinkedHashMap<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = now.minusMonths(i);
            String key = m.format(monthKeyFormatter);
            String label = m.format(monthDisplayFormatter);
            keyToDisplay.put(key, label);
            monthly.put(label, 0L);
        }

        List<JobApplication> all = applicationRepository.findAllByUser(user);
        for (JobApplication a : all) {
            if (a.getApplicationDate() != null) {
                String appKey = a.getApplicationDate().format(monthKeyFormatter);
                String label = keyToDisplay.get(appKey);
                if (label != null && monthly.containsKey(label)) {
                    monthly.put(label, monthly.get(label) + 1);
                }
            }
        }
        stats.setMonthlyTrend(monthly);

        // Chronological activity timeline
        stats.setActivityTimeline(buildActivityTimeline(user, all, historicalAnalyses));

        return stats;
    }

    private List<ActivityTimelineItemDto> buildActivityTimeline(User user, List<JobApplication> apps, List<ResumeAnalysis> analyses) {
        List<ActivityTimelineItemDto> timeline = new ArrayList<>();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

        if (user != null && user.getCreatedAt() != null) {
            timeline.add(new ActivityTimelineItemDto(
                    "Created CareerPulse Account",
                    "Completed profile onboarding and established career goal: " + (user.getTargetRole() != null ? user.getTargetRole() : "AI & Data Engineer"),
                    user.getCreatedAt(),
                    user.getCreatedAt().format(dtf),
                    "ACCOUNT",
                    "bi-person-check-fill",
                    "bg-primary"
            ));
        }

        // Resume milestones
        int ver = 1;
        for (ResumeAnalysis ra : analyses) {
            if (ra.getAnalyzedAt() != null) {
                timeline.add(new ActivityTimelineItemDto(
                        "Resume Analysis v" + ver + " Completed (" + ra.getAtsScore() + "/100)",
                        "Extracted skills and evaluated ATS compatibility. Identified key areas for optimization.",
                        ra.getAnalyzedAt(),
                        ra.getAnalyzedAt().format(dtf),
                        "RESUME",
                        "bi-file-earmark-check-fill",
                        "bg-purple"
                ));
            }
            ver++;
        }

        // Interview reminders & outcomes
        List<Reminder> interviewReminders = reminderRepository.findAllByUserAndTypeOrderByReminderDateDesc(user, ReminderType.INTERVIEW);
        for (Reminder rem : interviewReminders) {
            if (rem.getReminderDate() == null) continue;
            LocalDateTime ts = rem.getReminderDate().atTime(rem.getReminderTime() != null ? rem.getReminderTime() : LocalTime.of(10, 0));
            boolean completed = rem.isCompleted();
            timeline.add(new ActivityTimelineItemDto(
                    rem.getTitle(),
                    rem.getNotes() != null && !rem.getNotes().isBlank() ? rem.getNotes() : (completed ? "Interview completed." : "Upcoming interview scheduled."),
                    ts,
                    ts.format(dtf),
                    "INTERVIEW",
                    completed ? "bi-check2-circle" : "bi-calendar-event-fill",
                    completed ? "bg-success" : "bg-warning"
            ));
        }

        // Key application submissions (Top 6 most significant)
        for (JobApplication a : apps) {
            if (a.getApplicationDate() != null) {
                LocalDateTime appTs = a.getApplicationDate().atTime(11, 0);
                ApplicationStatus appStatus = a.getStatus() != null ? a.getStatus() : ApplicationStatus.APPLIED;
                String badge = switch (appStatus) {
                    case OFFER -> "bg-success";
                    case INTERVIEW -> "bg-warning";
                    case SHORTLISTED -> "bg-purple";
                    case REJECTED -> "bg-danger";
                    default -> "bg-info";
                };
                timeline.add(new ActivityTimelineItemDto(
                        "Application: " + a.getCompanyName() + " – " + a.getJobRole(),
                        "Status: " + appStatus.getDisplayName() + " | Location: " + (a.getLocation() != null ? a.getLocation() : "Not specified"),
                        appTs,
                        appTs.format(dtf),
                        "APPLICATION",
                        "bi-briefcase-fill",
                        badge
                ));
            }
        }

        // Sort chronologically descending
        timeline.sort((a, b) -> b.getTimestamp().compareTo(a.getTimestamp()));

        // Limit to top 15 most relevant activity events
        return timeline.size() > 15 ? timeline.subList(0, 15) : timeline;
    }
}
