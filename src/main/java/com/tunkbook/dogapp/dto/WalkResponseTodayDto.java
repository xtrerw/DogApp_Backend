package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class WalkResponseTodayDto {
    private Integer totalDistanceMeters;
    private Integer totalDurationSeconds;
    private Double avgSpeed;

    private List<WalkRouteDto> walks;
}
