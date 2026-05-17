package com.example.b1_ss02_it211.entity;

import java.time.LocalDateTime;

public class WishRecord {

    public enum WishStatus {
        GRANTED,
        REJECTED
    }

    public enum WishType {
        SUMMON_EVENT,
        ACTIVATE_EVENT,
        ASK_ORACLE
    }

    private Long id;
    private WishType wishType;
    private WishStatus status;
    private String message;
    private String requestDetail;
    private LocalDateTime timestamp;

    public WishRecord() {}

    public WishRecord(Long id, WishType wishType, WishStatus status,
                      String message, String requestDetail, LocalDateTime timestamp) {
        this.id = id;
        this.wishType = wishType;
        this.status = status;
        this.message = message;
        this.requestDetail = requestDetail;
        this.timestamp = timestamp;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public WishType getWishType() { return wishType; }
    public void setWishType(WishType wishType) { this.wishType = wishType; }

    public WishStatus getStatus() { return status; }
    public void setStatus(WishStatus status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getRequestDetail() { return requestDetail; }
    public void setRequestDetail(String requestDetail) { this.requestDetail = requestDetail; }

    public LocalDateTime getTimestamp() { return timestamp; }
    public void setTimestamp(LocalDateTime timestamp) { this.timestamp = timestamp; }
}
