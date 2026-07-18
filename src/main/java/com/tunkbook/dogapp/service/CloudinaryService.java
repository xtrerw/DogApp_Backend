package com.tunkbook.dogapp.service;

import org.springframework.web.multipart.MultipartFile;

public interface CloudinaryService {
    //图片cdn存储
    String uploadDogAvatar(MultipartFile avatarImage);
}
