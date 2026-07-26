package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class WalkResponseMonthDto {
    private String month; // yyyy-MM
    private String monthName;//julio
    private Integer percent;
    private Integer totalDistanceMeters;
    private String rank;
    private String rankImg;
}
