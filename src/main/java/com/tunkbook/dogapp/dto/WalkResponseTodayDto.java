package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalkResponseTodayDto {
    private Integer totalDistanceMeters;
    private Integer totalDurationSeconds;
    private Double avgSpeed;
}
