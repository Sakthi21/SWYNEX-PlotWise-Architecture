package com.plotwise.dto;

import java.time.LocalDateTime;

public class ApiMessageResponse {

    private String message;
    private LocalDateTime timestamp;

    public ApiMessageResponse(String message) {
        this.message = message;
        this.timestamp = LocalDateTime.now();
    }

    public String getMessage() {
        return message;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}

