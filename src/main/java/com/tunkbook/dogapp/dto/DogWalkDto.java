package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;
import java.util.List;

@Getter
@Setter
public class DogWalkDto {
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    private Integer distanceMeters;
    private Integer durationSeconds;

    private List<TrackPointDto> trackLine;
}
