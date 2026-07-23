package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class DogWalkDto {
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    private Integer distanceMeters;
    private Integer durationSeconds;
}
