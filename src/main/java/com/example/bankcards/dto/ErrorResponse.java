package com.example.bankcards.dto;

import lombok.Data;

@Data
public class ErrorResponse {
    private int status;
    private String message;
    private long timestamp = System.currentTimeMillis();

    public ErrorResponse(int status, String message) {
        this.status = status;
        this.message = message;
    }
}
