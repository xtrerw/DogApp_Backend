package com.tunkbook.dogapp.dto;

import lombok.Data;
import org.checkerframework.checker.units.qual.C;

import java.time.LocalDate;
import java.time.OffsetDateTime;

@Data
public class DogResponseDto {
    private Long id;
    private String name;
    private String breed;
    private String gender;
    private String dogType;
    private String avatarUrl;
    private LocalDate estimatedBirthDate;
    private OffsetDateTime createdAt;
}