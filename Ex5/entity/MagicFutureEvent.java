package com.example.b1_ss02_it211.entity;

public class MagicFutureEvent {

    public enum EventStatus {
        PENDING,
        ACTIVATED,
        CANCELLED
    }

    private Long id;
    private String title;
    private String category;
    private String targetYear;
    private EventStatus status;

    public MagicFutureEvent() {}

    public MagicFutureEvent(Long id, String title, String category, String targetYear, EventStatus status) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.targetYear = targetYear;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getTargetYear() { return targetYear; }
    public void setTargetYear(String targetYear) { this.targetYear = targetYear; }

    public EventStatus getStatus() { return status; }
    public void setStatus(EventStatus status) { this.status = status; }
}
