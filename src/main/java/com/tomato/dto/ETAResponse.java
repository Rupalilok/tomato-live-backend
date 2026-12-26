package com.tomato.dto;

import java.time.LocalDateTime;

public class ETAResponse {

    private Long orderId;
    private double distanceKm;
    private long estimatedMinutes;
    private LocalDateTime estimatedArrivalTime;

    public ETAResponse() {
    }

    public ETAResponse(Long orderId, double distanceKm,
            long estimatedMinutes, LocalDateTime estimatedArrivalTime) {
        this.orderId = orderId;
        this.distanceKm = distanceKm;
        this.estimatedMinutes = estimatedMinutes;
        this.estimatedArrivalTime = estimatedArrivalTime;
    }

    public Long getOrderId() {
        return orderId;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public long getEstimatedMinutes() {
        return estimatedMinutes;
    }

    public LocalDateTime getEstimatedArrivalTime() {
        return estimatedArrivalTime;
    }
}