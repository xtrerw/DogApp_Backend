package com.tunkbook.dogapp.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.OffsetDateTime;

@Getter
@Setter
public class WalkRouteDto {
    private OffsetDateTime startedAt;
    private OffsetDateTime endedAt;
    private String trackLine;
}
