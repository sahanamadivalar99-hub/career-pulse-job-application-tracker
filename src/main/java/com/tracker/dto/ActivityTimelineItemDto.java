package com.tracker.dto;

import java.time.LocalDateTime;

public class ActivityTimelineItemDto {
    private String title;
    private String description;
    private LocalDateTime timestamp;
    private String formattedDate;
    private String type;
    private String icon;
    private String badgeClass;

    public ActivityTimelineItemDto() {}

    public ActivityTimelineItemDto(String title, String description, LocalDateTime timestamp, String formattedDate, String type, String icon, String badgeClass) {
        this.title = title;
        this.description = description;
        this.timestamp = timestamp;
        this.formattedDate = formattedDate;
        this.type = type;
        this.icon = icon;
        this.badgeClass = badgeClass;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public String getFormattedDate() {
        return formattedDate;
    }

    public void setFormattedDate(String formattedDate) {
        this.formattedDate = formattedDate;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public String getBadgeClass() {
        return badgeClass;
    }

    public void setBadgeClass(String badgeClass) {
        this.badgeClass = badgeClass;
    }
}
