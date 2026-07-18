package com.tunkbook.dogapp.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class RegisterDogDto {
    private String dogName;
    private String breed;
    private String gender;
    private String dogType;
    private Integer ageMonths;
    private MultipartFile avatarImage;
}
